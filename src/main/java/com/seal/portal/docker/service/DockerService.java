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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class DockerService {

    private static final Logger log = LoggerFactory.getLogger(DockerService.class);

    private final DockerClient dockerClient;

    public DockerService(DockerClient dockerClient) {
        this.dockerClient = dockerClient;
    }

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
                log.info("Found existing container: {} ({}). Removing.", containerName, containerId);

                try {
                    dockerClient.stopContainerCmd(containerId).exec();
                    log.info("Container {} stopped.", containerName);
                } catch (NotFoundException e) {
                    // already stopped
                } catch (Exception e) {
                    log.warn("Failed to stop container {}: {}", containerName, e.getMessage());
                }

                dockerClient.removeContainerCmd(containerId).withForce(true).exec();
                log.info("Container {} removed.", containerName);
            }
        } catch (Exception e) {
            log.error("Pre-launch cleanup failed for {}: {}", containerName, e.getMessage());
        }

        if (hostPorts == null || containerPorts == null || hostPorts.size() != containerPorts.size()) {
            throw new IllegalArgumentException("Host and container port lists must be non-null and have the same size.");
        }

        Ports portBindings = new Ports();
        List<ExposedPort> exposedPorts = new ArrayList<>();

        for (int i = 0; i < hostPorts.size(); i++) {
            ExposedPort exposedPort = ExposedPort.tcp(containerPorts.get(i));
            exposedPorts.add(exposedPort);
            portBindings.bind(exposedPort, Ports.Binding.bindPort(hostPorts.get(i)));
        }

        HostConfig hostConfig = HostConfig.newHostConfig().withPortBindings(portBindings);

        CreateContainerCmd createContainerCmd = dockerClient.createContainerCmd(imageName)
                .withName(containerName)
                .withExposedPorts(exposedPorts)
                .withHostConfig(hostConfig);

        CreateContainerResponse container = createContainerCmd.exec();
        dockerClient.startContainerCmd(container.getId()).exec();

        return "Container " + containerName + " started with ID: " + container.getId() + " and port mappings: " + hostPorts + " -> " + containerPorts;
    }

    public Optional<String> getContainerStatus(String containerName) {
        return dockerClient.listContainersCmd()
                .withShowAll(true)
                .exec()
                .stream()
                .filter(c -> c.getNames() != null && c.getNames().length > 0 && c.getNames()[0].equals("/" + containerName))
                .findFirst()
                .map(Container::getStatus);
    }

    public Optional<String> getImageById(String imageId) {
        return dockerClient.listContainersCmd()
                .withShowAll(true)
                .exec()
                .stream()
                .filter(c -> c.getId() != null && c.getId().equals(imageId))
                .findFirst()
                .map(Container::getImage);
    }

    public List<Container> getContainers() {
        return dockerClient.listContainersCmd()
                .withShowAll(true)
                .exec()
                .stream()
                .sorted(Comparator.comparing(Container::getCreated).reversed())
                .collect(Collectors.toList());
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
            log.error("Image not found: {}", imageName);
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Error inspecting image {}: {}", imageName, e.getMessage());
            return new ArrayList<>();
        }
    }
}
