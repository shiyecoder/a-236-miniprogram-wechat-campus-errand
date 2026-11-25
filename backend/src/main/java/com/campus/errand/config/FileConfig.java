package com.campus.errand.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.io.File;

/**
 * 文件上传配置 - 确保上传目录存在
 */
@Configuration
public class FileConfig {

    @Value("${file.upload.path}")
    private String uploadPath;

    @PostConstruct
    public void init() {
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public String getUploadPath() {
        return uploadPath;
    }
}
