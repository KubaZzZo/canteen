package com.campus.canteen.controller.user;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.canteen.annotation.LoginUser;
import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.common.ResultCode;
import com.campus.canteen.entity.Store;
import com.campus.canteen.entity.StoreComment;
import com.campus.canteen.entity.User;
import com.campus.canteen.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺控制器
 */
@Slf4j
@RestController
@RequestMapping("/stores")
@Tag(name = "店铺接口", description = "店铺相关的API接口")
public class StoreController {

    @Autowired
    private StoreService storeService;

    @GetMapping
    @Operation(summary = "获取店铺列表", description = "分页获取店铺列表，支持关键词搜索")
    public ResponseResult<IPage<Store>> getStoreList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        
        IPage<Store> stores = storeService.getStoreList(page, size, keyword);
        return ResponseResult.success(stores);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取店铺详情", description = "根据店铺ID获取店铺详细信息")
    public ResponseResult<Store> getStoreDetail(@PathVariable Long id) {
        Store store = storeService.getStoreDetail(id);
        if (store != null) {
            return ResponseResult.success(store);
        } else {
            return ResponseResult.fail(ResultCode.STORE_NOT_FOUND);
        }
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "获取店铺评论", description = "分页获取指定店铺的评论列表")
    public ResponseResult<IPage<StoreComment>> getStoreComments(
            @PathVariable Long id,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        
        IPage<StoreComment> comments = storeService.getStoreComments(id, page, size);
        return ResponseResult.success(comments);
    }

    @PostMapping("/{id}/comments")
    @Operation(summary = "添加店铺评论", description = "为指定店铺添加评论")
    public ResponseResult<String> addStoreComment(
            @PathVariable Long id,
            @LoginUser User currentUser,
            @RequestParam String content) {

        if (StringUtils.isBlank(content)) {
            return ResponseResult.fail(ResultCode.PARAM_ERROR);
        }

        boolean success = storeService.addStoreComment(id, currentUser.getId(), content);
        if (success) {
            return ResponseResult.success("评论成功");
        } else {
            return ResponseResult.fail("评论失败");
        }
    }
}
