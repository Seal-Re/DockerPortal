package com.seal.portal.service.impl;

import com.github.dockerjava.api.model.Container;
import com.seal.portal.docker.service.DockerService;
import com.seal.portal.dto.DockerContainers;
import com.seal.portal.dto.DockerImages;
import com.seal.portal.entity.DockerImageDto;
import com.seal.portal.entity.DockerStatus;
import com.seal.portal.service.PortalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PortalServiceImpl implements PortalService {

    private final DockerService dockerService;

    public PortalServiceImpl(DockerService dockerService) {
        this.dockerService = dockerService;
    }

    @Override
    public ResponseEntity<List<String>> startImages(DockerImages dockerImages) {

        if (dockerImages == null || dockerImages.getDockerImages() == null || dockerImages.getDockerImages().isEmpty()) {
            return new ResponseEntity<>(List.of("请求体中没有Docker镜像"), HttpStatus.BAD_REQUEST);
        }

        List<String> result = new ArrayList<>();

        for (DockerImageDto image : dockerImages.getDockerImages()) {
            String imageName = image.getImageName();
            String containerName = image.getContainerName();

            List<Integer> containerPorts = dockerService.getExposedPortsByImageName(imageName);
            List<Integer> hostPorts = new ArrayList<>(containerPorts);

            if (containerPorts.isEmpty()) {
                result.add("Warning: Image " + imageName + " has no exposed ports. Container " + containerName + " will start without port binding.");
            } else {
                result.add("Info: Mapping ports (Host:Container) " + hostPorts + ":" + containerPorts);
            }

            result.add(dockerService.startContainer(imageName, containerName, hostPorts, containerPorts));
        }

        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    public ResponseEntity<List<String>> getStatus(DockerContainers names) {

        if (names == null || names.getContainerName().isEmpty()) {
            return new ResponseEntity<>(List.of("请求体中没有容器名称"), HttpStatus.BAD_REQUEST);
        }

        List<String> result = new ArrayList<>();

        for (String name : names.getContainerName()) {
            DockerStatus dockerStatus = new DockerStatus();
            dockerStatus.setContainerName(name);
            dockerStatus.setStatus(dockerService.getContainerStatus(name).orElse("获取失败"));
            result.add(dockerStatus.toString());
        }

        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    public ResponseEntity<List<Container>> getImages() {
        return new ResponseEntity<>(dockerService.getContainers(), HttpStatus.OK);
    }

    public String getImageById(String imageId) {
        return dockerService.getImageById(imageId).orElse(null);
    }
}
