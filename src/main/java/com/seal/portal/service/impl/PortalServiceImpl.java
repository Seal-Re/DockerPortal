package com.seal.portal.service.impl;

import com.seal.portal.docker.service.DockerService;
import com.seal.portal.dto.DockerContainers;
import com.seal.portal.entity.DockerImage;
import com.seal.portal.dto.DockerImages;
import com.seal.portal.entity.DockerStatus;
import com.seal.portal.entity.ImageConfig;
import com.seal.portal.service.PortalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PortalServiceImpl implements PortalService {

    @Autowired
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

        for (DockerImage image : dockerImages.getDockerImages()) {
            String imageName = image.getImageName();
            String containerName = image.getContainerName();
            int hostPort = image.getHostPort();
            int containerPort = image.getContainerPort();
            result.add(dockerService.startContainer(imageName, containerName, hostPort, containerPort));
        }

        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    public ResponseEntity<List<String>> getStatus(DockerContainers names) {

        if (names == null || names.getContainerName().isEmpty()) {
            return new ResponseEntity<>(List.of("请求体中没有容器名称"), HttpStatus.BAD_REQUEST);
        }

        List<String> result = new ArrayList<>();

        for (String name : names.getContainerName()) {
            String containerName = name;
            Optional<String> status = dockerService.getContainerStatus(containerName);

            DockerStatus dockerStatus = new DockerStatus();
            dockerStatus.setContainerName(containerName);
            dockerStatus.setStatus(status.orElse("获取失败"));

            result.add(dockerStatus.toString());
        }

        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    public ResponseEntity<List<Object>> getImages() {
        List<Object> result = dockerService.getContainers();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    public String getImageById(String imageId) {
        Optional<String> image = dockerService.getImageById(imageId);
        if (image.isPresent()) {
            return image.get();
        }
        return null;
    }
}
