package com.seal.portal.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.seal.portal.entity.ImageConfig;
import com.seal.portal.mapper.ImageConfigMapper;
import com.seal.portal.service.ImageConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

@Service
@Slf4j
public class ImageConfigServiceImpl extends ServiceImpl<ImageConfigMapper, ImageConfig> implements ImageConfigService {

    @Autowired
    private ImageConfigMapper imageConfigMapper;

    /**
     * '
     * @param imageConfig
     * @return
     */
    public ResponseEntity<ImageConfig> add(ImageConfig imageConfig){
        Boolean flag = this.save(imageConfig);
        if(flag){
            return ResponseEntity.ok(imageConfig);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     *
     * @param image
     * @return
     */
    public ResponseEntity<ImageConfig> getConfig(String image) {
        if(image == null){
            return ResponseEntity.badRequest().build();
        }
        ImageConfig imageConfig = imageConfigMapper.findByImageName(image);
        if(imageConfig == null){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(imageConfig);
    }
}
