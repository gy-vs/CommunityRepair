package com.repair.controller;

import com.repair.service.FileService;
import com.repair.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件控制器
 */
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        String url = fileService.upload(file);
        return Result.success(url);
    }

    /**
     * 获取文件（日期格式路径）
     */
    @GetMapping("/{year}/{month}/{day}/{filename}")
    public ResponseEntity<byte[]> getFile(
            @PathVariable String year,
            @PathVariable String month,
            @PathVariable String day,
            @PathVariable String filename) {
        
        String path = year + "/" + month + "/" + day + "/" + filename;
        byte[] data = fileService.getFile(path);
        
        MediaType mediaType = getMediaType(filename);
        
        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(data);
    }

    /**
     * 获取示例图片
     */
    @GetMapping("/sample/{filename}")
    public ResponseEntity<byte[]> getSampleFile(@PathVariable String filename) {
        String path = "sample/" + filename;
        byte[] data = fileService.getFile(path);
        
        MediaType mediaType = getMediaType(filename);
        
        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(data);
    }

    private MediaType getMediaType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        return switch (extension) {
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            case "webp" -> MediaType.valueOf("image/webp");
            case "bmp" -> MediaType.valueOf("image/bmp");
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }
}
