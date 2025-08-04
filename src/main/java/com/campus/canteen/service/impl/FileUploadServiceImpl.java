package com.campus.canteen.service.impl;

import com.campus.canteen.common.ResultCode;
import com.campus.canteen.exception.BusinessException;
import com.campus.canteen.service.FileUploadService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传服务实现类
 */
@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Value("${file.upload.path:/uploads/}")
    private String uploadPath;

    @Value("${file.upload.max-size:10MB}")
    private DataSize maxFileSize; // 默认10MB

    @Value("${file.upload.allowed-types:jpg,jpeg,png,gif}")
    private String allowedTypes;

    @Value("${server.servlet.context-path:/api}")
    private String contextPath;

    @Value("${server.port:8080}")
    private String serverPort;

    @Override
    public String uploadImage(MultipartFile file) {
        try {
            // 验证文件
            validateFile(file);

            // 生成文件路径
            String fileName = generateFileName(file.getOriginalFilename());
            String relativePath = generateRelativePath(fileName);
            String fullPath = uploadPath + relativePath;

            // 创建目录
            createDirectoryIfNotExists(fullPath);

            // 保存文件
            File destFile = new File(fullPath);
            file.transferTo(destFile);

            // 返回访问URL
            return generateFileUrl(relativePath);

        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public List<String> uploadImages(MultipartFile[] files) {
        List<String> fileUrls = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                String fileUrl = uploadImage(file);
                fileUrls.add(fileUrl);
            } catch (Exception e) {
                log.error("批量上传文件失败: {}", e.getMessage());
                // 继续处理其他文件
            }
        }
        
        return fileUrls;
    }

    @Override
    public boolean deleteImage(String fileUrl) {
        try {
            if (StringUtils.isBlank(fileUrl)) {
                return false;
            }

            // 从URL中提取文件路径
            String relativePath = extractRelativePathFromUrl(fileUrl);
            if (relativePath == null) {
                return false;
            }

            String fullPath = uploadPath + relativePath;
            File file = new File(fullPath);
            
            if (file.exists() && file.isFile()) {
                return file.delete();
            }
            
            return false;
        } catch (Exception e) {
            log.error("删除文件失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean isValidFileType(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return false;
        }

        String extension = getFileExtension(fileName).toLowerCase();
        String[] allowedTypeArray = allowedTypes.split(",");
        
        return Arrays.asList(allowedTypeArray).contains(extension);
    }

    @Override
    public boolean isValidFileSize(long fileSize) {
        return fileSize > 0 && fileSize <= maxFileSize.toBytes();
    }

    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }

        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isBlank(originalFilename)) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }

        // 验证文件类型
        if (!isValidFileType(originalFilename)) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED);
        }

        // 验证文件大小
        if (!isValidFileSize(file.getSize())) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED);
        }
    }

    /**
     * 生成文件名
     */
    private String generateFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid + "." + extension;
    }

    /**
     * 生成相对路径
     */
    private String generateRelativePath(String fileName) {
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        return datePath + "/" + fileName;
    }

    /**
     * 创建目录
     */
    private void createDirectoryIfNotExists(String fullPath) throws IOException {
        Path path = Paths.get(fullPath);
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

    /**
     * 生成文件访问URL
     */
    private String generateFileUrl(String relativePath) {
        return "http://localhost:" + serverPort + contextPath + "/uploads/" + relativePath;
    }

    /**
     * 从URL中提取相对路径
     */
    private String extractRelativePathFromUrl(String fileUrl) {
        if (StringUtils.isBlank(fileUrl)) {
            return null;
        }

        String uploadsPrefix = "/uploads/";
        int index = fileUrl.indexOf(uploadsPrefix);
        if (index == -1) {
            return null;
        }

        return fileUrl.substring(index + uploadsPrefix.length());
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        
        return fileName.substring(lastDotIndex + 1);
    }
} 