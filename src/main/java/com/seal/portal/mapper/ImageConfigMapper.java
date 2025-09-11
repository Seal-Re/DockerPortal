package com.seal.portal.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seal.portal.entity.ImageConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ImageConfigMapper extends BaseMapper<ImageConfig> {
    ImageConfig findByImageName(@Param("imageName") String imageName);
}
