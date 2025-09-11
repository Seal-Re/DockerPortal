package com.seal.portal.controller;

import com.seal.portal.entity.ImageConfig;
import com.seal.portal.service.ImageConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/image")
public class ImageConfigController {

    @Autowired
    private ImageConfigService imageConfigService;

    @PostMapping("/add")
    public ResponseEntity<ImageConfig> add(@RequestBody ImageConfig imageConfig){
        return imageConfigService.add(imageConfig);
    }

}
