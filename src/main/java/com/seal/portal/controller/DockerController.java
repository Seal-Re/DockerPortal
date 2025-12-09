package com.seal.portal.controller;

import com.github.dockerjava.api.model.Container;
import com.seal.portal.dto.DockerContainers;
import com.seal.portal.dto.DockerImages;
import com.seal.portal.entity.ImageConfig;
import com.seal.portal.service.ImageConfigService;
import com.seal.portal.service.PortalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/docker")
public class DockerController {

    @Autowired
    private PortalService portalService;
    @Autowired
    private ImageConfigService imageConfigService;

    /**
     * 传入参数，启动docker镜像
     * @param dockerImages
     * @return 返回列表字符串
     */

    @PostMapping("/start")
    public ResponseEntity<List<String>> startService(@RequestBody DockerImages dockerImages) {
        return portalService.startImages(dockerImages);
    }

    /**
     * 传入容器名称，查询对应容器的状态
     * @param dockerContainers
     * @return 状态列表
     */
    @GetMapping("/status")
    public ResponseEntity<List<String>> getServiceStatus(@RequestBody DockerContainers dockerContainers) {
        return portalService.getStatus(dockerContainers);
    }

    /**
     * 查询全部镜像
     * @return 返回Container的列表
     */
    @GetMapping("/images")
    public ResponseEntity<List<Container>> getImages() {
        return portalService.getImages();
    }

    /**
     *
     * @param imageId
     * @return
     */
    @GetMapping("/getConfig")
    public ResponseEntity<ImageConfig> getConfig(@RequestParam String imageId) {
        String image = portalService.getImageById(imageId);
        return imageConfigService.getConfig(image);
    }

}