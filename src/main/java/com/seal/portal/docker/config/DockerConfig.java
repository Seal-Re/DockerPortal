package com.seal.portal.docker.config;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.transport.DockerHttpClient;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Docker客户端配置类。
 * 负责创建和配置 DockerClient 的实例，并将其作为Spring Bean暴露。
 */
@Configuration
public class DockerConfig {

    @Bean
    public DockerClient dockerClient() {
        // 默认的Docker客户端配置
        DefaultDockerClientConfig config = new DefaultDockerClientConfig.Builder()
                .withDockerHost("tcp://192.168.1.97:2375")
                .withApiVersion("1.41") // 设置API版本
                .build();

        // HttpClient 5的HTTP客户端实例
        DockerHttpClient httpClient = new ApacheDockerHttpClient.Builder()
                .dockerHost(config.getDockerHost())
                .sslConfig(config.getSSLConfig())
                .connectionTimeout(Duration.ofSeconds(30)) // 设置连接超时
                .responseTimeout(Duration.ofSeconds(45)) // 设置响应超时
                .build();

        // 用配置和HTTP客户端创建DockerClient实例
        return DockerClientImpl.getInstance(config, httpClient);
    }
}
