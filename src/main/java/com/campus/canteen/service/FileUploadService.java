package com.campus.canteen.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件上传服务接口
 */
public interface FileUploadService {

    /**
     * 上传单张图片
     */
    String uploadImage(MultipartFile file);

    /**
     * 批量上传图片
     */
    List<String> uploadImages(MultipartFile[] files);

    /**
     * 删除图片
     */
    boolean deleteImage(String fileUrl);

    /**
     * 验证文件类型
     */
    boolean isValidFileType(String fileName);

    /**
     * 验证文件大小
     */
    boolean isValidFileSize(long fileSize);
} 