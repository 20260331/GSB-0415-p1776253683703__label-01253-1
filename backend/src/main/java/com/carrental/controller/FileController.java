package com.carrental.controller;

import com.carrental.common.BusinessException;
import com.carrental.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping(value = "/file", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class FileController {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.base-url:}")
    private String baseUrl;

    private static final List<String> ALLOWED_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    @PostConstruct
    public void init() {
        // 创建上传目录
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            log.info("创建上传目录: {}, 成功: {}", dir.getAbsolutePath(), created);
        }
        log.info("文件上传目录配置: {}, 绝对路径: {}", uploadDir, dir.getAbsolutePath());
    }

    /**
     * 上传图片
     */
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new BusinessException("只支持 JPG、PNG、GIF、WEBP 格式的图片");
        }

        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("图片大小不能超过 5MB");
        }

        try {
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

            // 保存文件
            Path filePath = Paths.get(uploadDir, newFilename);
            Files.write(filePath, file.getBytes());

            // 返回访问URL
            String fileUrl = "/api/file/image/" + newFilename;
            log.info("文件上传成功: {}", fileUrl);

            return Result.success("上传成功", fileUrl);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败，请重试");
        }
    }

    /**
     * 获取图片
     */
    @GetMapping(value = "/image/{filename}", produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE})
    public byte[] getImage(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(uploadDir, filename);
            log.debug("读取图片: {}, 绝对路径: {}", filename, filePath.toAbsolutePath());
            if (!Files.exists(filePath)) {
                log.warn("图片不存在: {}", filePath.toAbsolutePath());
                throw new BusinessException("图片不存在");
            }
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            log.error("读取图片失败", e);
            throw new BusinessException("读取图片失败");
        }
    }

    /**
     * 获取子目录下的图片 (如 vehicles/xxx.jpg)
     */
    @GetMapping(value = "/image/{subdir}/{filename}", produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE})
    public byte[] getSubdirImage(@PathVariable String subdir, @PathVariable String filename) {
        try {
            // 安全检查：防止路径遍历攻击
            if (subdir.contains("..") || filename.contains("..")) {
                throw new BusinessException("非法路径");
            }
            Path filePath = Paths.get(uploadDir, subdir, filename);
            if (!Files.exists(filePath)) {
                throw new BusinessException("图片不存在");
            }
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            log.error("读取图片失败", e);
            throw new BusinessException("读取图片失败");
        }
    }
}
