package com.repair.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储服务接口
 */
public interface FileService {

    /**
     * 上传文件
     * @param file 文件
     * @return 文件访问URL
     */
    String upload(MultipartFile file);

    /**
     * 获取文件字节数组
     * @param path 文件相对路径
     * @return 文件字节数组
     */
    byte[] getFile(String path);

    /**
     * 删除文件
     * @param filename 文件名
     */
    void delete(String filename);
}
