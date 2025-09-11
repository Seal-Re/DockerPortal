package com.seal.portal.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.seal.portal.entity.ImageConfig;
import org.springframework.http.ResponseEntity;

public interface ImageConfigService extends IService<ImageConfig> {

    ResponseEntity<ImageConfig> add(ImageConfig imageConfig);

    ResponseEntity<ImageConfig> getConfig(String imageId);

}
