package com.seal.portal.docker.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Ports;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.ExposedPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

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
     * @param hostPort      对外端口
     * @param containerPort 容器内部端口
     * @return 容器的ID和状态信息
     */
    public String startContainer(String imageName, String containerName, int hostPort, int containerPort) {
        // 创建ExposedPort对象，声明容器内部暴露的端口
        ExposedPort exposedPort = ExposedPort.tcp(containerPort);

        // 创建Ports.Binding对象，将宿主机端口绑定到容器端口
        Ports.Binding binding = Ports.Binding.bindPort(hostPort);

        // 创建Ports对象，并将绑定关系添加进去
        Ports portBindings = new Ports();
        portBindings.bind(exposedPort, binding);

        // 使用withPortBindings方法来设置主机配置，包括端口绑定
        HostConfig hostConfig = HostConfig.newHostConfig().withPortBindings(portBindings);

        // 创建容器命令，指定镜像、名称、暴露端口和主机配置
        CreateContainerCmd createContainerCmd = dockerClient.createContainerCmd(imageName)
                .withName(containerName)
                .withExposedPorts(exposedPort)
                .withHostConfig(hostConfig);

        // 执行创建命令
        CreateContainerResponse container = createContainerCmd.exec();

        // 启动容器
        dockerClient.startContainerCmd(container.getId()).exec();

        return "Container " + containerName + " started with ID: " + container.getId();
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

    public List<Object> getContainers() {
        // 列出所有容器（包括已停止的）
        List<Container> containers = dockerClient.listContainersCmd()
                .withShowAll(true)
                .exec();

        List<Object> result = new ArrayList<>();

        for (Container container : containers) {
            result.add(container);
        }

        return result;
    }
}
