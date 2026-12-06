package com.onlineedu.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 文件上传配置：把 application.yml 里 file.* 的值读进这个对象
 */
@Data
@Component
@ConfigurationProperties(prefix = "file")
public class FileConfig {

    /** 文件存磁盘的目录，如 D:/java/project/OnlineEducationPlatform/uploads/ */
    private String uploadDir;

    /** 访问前缀，如 /uploads/ */
    private String accessPrefix;
}