package com.campus.canteen.controller.user;

import com.campus.canteen.annotation.LoginUser;
import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.common.ResultCode;
import com.campus.canteen.entity.User;
import com.campus.canteen.service.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/upload")
@Tag(name = "文件上传接口", description = "文件上传相关的API接口")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping("/image")
    @Operation(summary = "上传图片", description = "上传单张图片")
    public ResponseResult<String> uploadImage(
            @LoginUser User currentUser,
            @RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            return ResponseResult.fail(ResultCode.PARAM_ERROR);
        }

        String fileUrl = fileUploadService.uploadImage(file);
        if (fileUrl != null) {
            return ResponseResult.success("上传成功", fileUrl);
        } else {
            return ResponseResult.fail(ResultCode.FILE_UPLOAD_FAILED);
        }
    }

    @PostMapping("/images")
    @Operation(summary = "批量上传图片", description = "批量上传多张图片")
    public ResponseResult<List<String>> uploadImages(
            @LoginUser User currentUser,
            @RequestParam("files") MultipartFile[] files) {
        
        if (files == null || files.length == 0) {
            return ResponseResult.fail(ResultCode.PARAM_ERROR);
        }

        List<String> fileUrls = fileUploadService.uploadImages(files);
        if (fileUrls != null && !fileUrls.isEmpty()) {
            return ResponseResult.success("上传成功", fileUrls);
        } else {
            return ResponseResult.fail(ResultCode.FILE_UPLOAD_FAILED);
        }
    }

    @DeleteMapping("/image")
    @Operation(summary = "删除图片", description = "删除指定图片")
    public ResponseResult<String> deleteImage(
            @LoginUser User currentUser,
            @RequestParam String fileUrl) {
        
        boolean success = fileUploadService.deleteImage(fileUrl);
        if (success) {
            return ResponseResult.success("删除成功");
        } else {
            return ResponseResult.fail("删除失败");
        }
    }
} 