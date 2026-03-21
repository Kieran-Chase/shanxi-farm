package com.farm.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class FileService {

    public String uploadFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new RuntimeException("文件不能为空");

        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".")
            ? originalName.substring(originalName.lastIndexOf(".")) : "";
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

        // 用 user.dir 获取 JVM 启动目录（即项目根目录），彻底绕开 Tomcat 临时目录
        String realPath = System.getProperty("user.dir") + File.separator + "uploads";
        File dir = new File(realPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File dest = new File(dir, fileName);
        file.transferTo(dest.getAbsoluteFile());

        return "/uploads/" + fileName;
    }
}

