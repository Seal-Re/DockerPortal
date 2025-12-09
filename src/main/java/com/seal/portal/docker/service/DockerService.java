package com.seal.portal.docker.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.InspectImageResponse;
import com.github.dockerjava.api.exception.NotFoundException;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Ports;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.ExposedPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Docker服务类，封装了与Docker守护进程交互的业务逻辑。
 * 依赖于 DockerClient Bean来执行各种Docker命令。
 */
@Service
public class DockerService {

    private final DockerClient dockerClient;

    @Autowired
    public DockerService(DockerClient dockerClient) {
        this.dockerClient = dockerClient;
    }

    /**
     * 启动一个Docker容器。
     *
     * @param imageName     镜像名称
     * @param containerName 容器名称
     * @param hostPorts      对外端口
     * @param containerPorts 容器内部端口
     * @return 容器的ID和状态信息
     */
    public String startContainer(String imageName, String containerName, List<Integer> hostPorts, List<Integer> containerPorts) {

        try {
            Optional<Container> existingContainer = dockerClient.listContainersCmd()
                    .withShowAll(true)
                    .exec()
                    .stream()
                    .filter(c -> Stream.of(c.getNames()).anyMatch(name -> name.equals("/" + containerName)))
                    .findFirst();

            if (existingContainer.isPresent()) {
                String containerId = existingContainer.get().getId();

                System.out.println("Found existing container named: " + containerName + " (" + containerId + "). Attempting to remove it.");

                try {
                    dockerClient.stopContainerCmd(containerId).exec();
                    System.out.println("Container " + containerName + " stopped successfully.");
                } catch (NotFoundException e) {
                } catch (Exception e) {
                    System.err.println("Warning: Failed to stop container " + containerName + ": " + e.getMessage());
                }

                dockerClient.removeContainerCmd(containerId)
                        .withForce(true) // 强制删除，包括删除匿名卷
                        .exec();
                System.out.println("Container " + containerName + " removed successfully.");
            }
        } catch (Exception e) {
            System.err.println("Error during pre-launch cleanup for " + containerName + ": " + e.getMessage());
        }


        // 基本校验
        if (hostPorts == null || containerPorts == null || hostPorts.size() != containerPorts.size()) {
            throw new IllegalArgumentException("Host and container port lists must be non-null and have the same size.");
        }

        Ports portBindings = new Ports();
        List<ExposedPort> exposedPorts = new ArrayList<>();

        // 遍历列表，设置所有端口映射
        for (int i = 0; i < hostPorts.size(); i++) {
            int hostPort = hostPorts.get(i);
            int containerPort = containerPorts.get(i);

            // 创建ExposedPort对象，声明容器内部暴露的端口
            ExposedPort exposedPort = ExposedPort.tcp(containerPort);
            exposedPorts.add(exposedPort); // 收集所有暴露端口

            // 创建Ports.Binding对象，将宿主机端口绑定到容器端口
            Ports.Binding binding = Ports.Binding.bindPort(hostPort);

            // 将绑定关系添加进去
            portBindings.bind(exposedPort, binding);
        }

        // 使用withPortBindings方法来设置主机配置
        HostConfig hostConfig = HostConfig.newHostConfig().withPortBindings(portBindings);

        // 创建容器命令，指定镜像、名称、所有暴露端口和主机配置
        CreateContainerCmd createContainerCmd = dockerClient.createContainerCmd(imageName)
                .withName(containerName) // 沿用传入的名称，现在保证了唯一性
                .withExposedPorts(exposedPorts)
                .withHostConfig(hostConfig);

        // 执行创建命令
        CreateContainerResponse container = createContainerCmd.exec();

        // 启动容器
        dockerClient.startContainerCmd(container.getId()).exec();

        return "Container " + containerName + " started with ID: " + container.getId() + " and port mappings: " + hostPorts + " -> " + containerPorts;
    }

    /**
     * 获取指定容器的状态。
     *
     * @param containerName 容器名称
     * @return 容器状态的Optional<String>，如果找不到则返回Optional.empty()
     */
    public Optional<String> getContainerStatus(String containerName) {
        // 列出所有容器（包括已停止的）
        List<Container> containers = dockerClient.listContainersCmd()
                .withShowAll(true)
                .exec();

        // 使用Java Stream API查找名称匹配的容器
        Optional<Container> container = containers.stream()
                // 增加空值和长度检查，防止名称为空时报错
                .filter(c -> c.getNames() != null && c.getNames().length > 0 && c.getNames()[0].equals("/" + containerName))
                .findFirst();

        // 如果找到容器，则返回其状态；否则返回Optional.empty()
        return container.map(Container::getStatus);
    }

    /**
     * 获取指定id对应的容器镜像。
     *
     * @param imageId 容器id
     * @return 镜像名称
     */
    public Optional<String> getImageById(String imageId) {
        // 列出所有容器（包括已停止的）
        List<Container> containers = dockerClient.listContainersCmd()
                .withShowAll(true)
                .exec();

        // 使用Java Stream API查找名称匹配的容器
        Optional<Container> container = containers.stream()
                // 增加空值和长度检查，防止名称为空时报错
                .filter(c -> c.getId() != null  && c.getId().equals(imageId))
                .findFirst();

        return container.map(Container::getImage);
    }

    public List<Container> getContainers() {

        List<Container> allContainers = dockerClient.listContainersCmd()
                .withShowAll(true)
                .exec();

        List<Container> sortedContainers = allContainers.stream()
                .sorted(Comparator.comparing(Container::getCreated).reversed())
                .collect(Collectors.toList());


        return sortedContainers;
    }

    public List<Integer> getExposedPortsByImageName(String imageName) {
        try {
            InspectImageResponse imageResponse = dockerClient.inspectImageCmd(imageName).exec();

            ExposedPort[] exposedPortsArray = imageResponse.getConfig().getExposedPorts();

            if (exposedPortsArray == null || exposedPortsArray.length == 0) {
                return new ArrayList<>();
            }

            return Arrays.stream(exposedPortsArray)
                    .map(ExposedPort::getPort)
                    .collect(Collectors.toList());

        } catch (NotFoundException e) {
            System.err.println("Error: Image not found: " + imageName);
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error inspecting image " + imageName + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
