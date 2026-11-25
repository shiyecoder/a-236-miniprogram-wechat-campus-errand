package com.campus.errand.service;

import com.campus.errand.config.FileConfig;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传服务 - 文件保存到D盘项目目录
 */
@Service
public class FileService {

    @Resource
    private FileConfig fileConfig;

    /**
     * 上传文件，返回访问路径
     */
    public String upload(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".") 
                ? originalName.substring(originalName.lastIndexOf(".")) : "";
        String dateDir = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        String relativePath = dateDir + "/" + fileName;
        File dest = new File(fileConfig.getUploadPath(), relativePath);
        dest.getParentFile().mkdirs();
        file.transferTo(dest);
        return "/uploads/" + relativePath;
    }
}
