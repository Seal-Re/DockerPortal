package com.seal.portal.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ImageConfig")
public class ImageConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("image_name")
    private String imageName;

    @TableField("inter_config")
    private String interConfig;


    @TableField("version")
    private String version;

    @TableField("url")
    private String url;

}
