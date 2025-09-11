package com.seal.portal.service;

import com.seal.portal.dto.DockerContainers;
import com.seal.portal.dto.DockerImages;
import com.seal.portal.entity.ImageConfig;
import org.springframework.http.ResponseEntity;

import java.util.List;


public interface PortalService {

    ResponseEntity<List<String>> startImages(DockerImages dockerImages);
    ResponseEntity<List<String>> getStatus(DockerContainers names);
    ResponseEntity<List<Object>> getImages();
    String getImageById(String imageId);

}
