package com.repair.service.impl;

import com.repair.exception.BusinessException;
import com.repair.service.FileService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 本地文件存储服务实现
 */
@Slf4j
@Service
public class LocalFileServiceImpl implements FileService {

    @Value("${file.storage.local.path}")
    private String storagePath;

    @Value("${file.storage.local.url-prefix}")
    private String urlPrefix;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    @PostConstruct
    public void init() {
        try {
            Path path = Paths.get(storagePath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            log.info("文件存储目录: {}, 绝对路径: {}", storagePath, path.toAbsolutePath());
        } catch (IOException e) {
            log.error("创建文件存储目录失败", e);
        }
    }

    @Override
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(BusinessException.FILE_UPLOAD_FAILED, "文件不能为空");
        }

        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(BusinessException.FILE_SIZE_EXCEEDED, "文件大小不能超过10MB");
        }

        // 获取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);

        // 检查文件类型
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BusinessException(BusinessException.FILE_TYPE_NOT_SUPPORTED, 
                    "不支持的文件类型，仅支持: " + String.join(", ", ALLOWED_EXTENSIONS));
        }

        // 生成新文件名（按日期分目录）
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFilename = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        String relativePath = dateDir + "/" + newFilename;

        try {
            // 创建日期目录
            Path dirPath = Paths.get(storagePath, dateDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            // 保存文件
            Path filePath = Paths.get(storagePath, relativePath);
            Files.write(filePath, file.getBytes());

            log.info("文件上传成功: {}, 完整路径: {}", relativePath, filePath.toAbsolutePath());

            String url = urlPrefix + "/" + relativePath;
            log.info("返回URL: {}", url);
            return url;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException(BusinessException.FILE_UPLOAD_FAILED, "文件上传失败");
        }
    }

    @Override
    public byte[] getFile(String path) {
        try {
            // 移除可能的前导斜杠
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            
            // 路径穿越防护：验证路径不包含危险字符
            if (path.contains("..") || path.contains("\\") || path.startsWith("/")) {
                log.warn("检测到路径穿越尝试: {}", path);
                throw new BusinessException(BusinessException.PARAM_ERROR, "非法文件路径");
            }
            
            Path basePath = Paths.get(storagePath).toAbsolutePath().normalize();
            Path filePath = basePath.resolve(path).normalize();
            
            // 确保解析后的路径仍在存储目录内
            if (!filePath.startsWith(basePath)) {
                log.warn("路径穿越攻击被阻止: {} -> {}", path, filePath);
                throw new BusinessException(BusinessException.PARAM_ERROR, "非法文件路径");
            }
            
            log.debug("读取文件: {}, 完整路径: {}", path, filePath.toAbsolutePath());
            
            if (!Files.exists(filePath)) {
                log.error("文件不存在: {}", filePath.toAbsolutePath());
                throw new BusinessException(BusinessException.FILE_NOT_FOUND, "文件不存在");
            }
            return Files.readAllBytes(filePath);
        } catch (BusinessException e) {
            throw e;
        } catch (IOException e) {
            log.error("读取文件失败: {}", path, e);
            throw new BusinessException(BusinessException.FILE_NOT_FOUND, "文件读取失败");
        }
    }

    @Override
    public void delete(String filename) {
        try {
            Path filePath = Paths.get(storagePath, filename);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("文件删除成功: {}", filename);
            }
        } catch (IOException e) {
            log.error("删除文件失败: {}", filename, e);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
