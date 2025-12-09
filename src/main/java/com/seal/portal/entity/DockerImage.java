package com.seal.portal.entity;

import lombok.Data;

import java.util.List;

@Data
public class DockerImage {

    private String imageName;
    private String containerName;
    private List<Integer> hostPort;
    private List<Integer> containerPort;

}
