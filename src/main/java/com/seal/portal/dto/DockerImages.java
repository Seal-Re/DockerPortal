package com.seal.portal.dto;

import com.seal.portal.entity.DockerImage;
import lombok.Data;

import java.util.List;

@Data
public class DockerImages {

    private List<DockerImage> dockerImages;
}
