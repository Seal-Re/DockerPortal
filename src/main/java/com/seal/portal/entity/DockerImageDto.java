package com.seal.portal.entity;

import lombok.Data;

import java.util.List;

@Data
public class DockerImageDto {

    private String imageName;
    private String containerName;
    private Integer hostPort;
    private Integer containerPort;

}
