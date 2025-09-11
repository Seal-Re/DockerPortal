package com.seal.portal.entity;

import lombok.Data;

@Data
public class DockerImage {

    private String imageName;
    private String containerName;
    private int hostPort;
    private int containerPort;

}
