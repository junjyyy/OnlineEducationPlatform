package com.onlineedu.controller;

import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.dto.BannerRequest;
import com.onlineedu.entity.Banner;
import com.onlineedu.service.BannerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 管理员端 Banner 管理
 * 单独一个 Controller，与 AdminController 平行，避免 AdminController 越来越长
 */
@RequireRole("ADMIN")
@RestController
@RequestMapping("/api/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerService bannerService;

    /** 查看全部 Banner（含已停用），按 sort 升序 */
    @GetMapping
    public Result<List<Banner>> list() {
        return Result.success(bannerService.listAll());
    }

    /** 新增 Banner（新建默认启用） */
    @PostMapping
    public Result<Banner> create(@RequestBody @Valid BannerRequest request) {
        return Result.success(bannerService.createBanner(request));
    }

    /** 修改 Banner（不改启用状态） */
    @PutMapping("/{id}")
    public Result<Banner> update(@PathVariable Long id,
                                 @RequestBody @Valid BannerRequest request) {
        return Result.success(bannerService.updateBanner(id, request));
    }

    /** 启用 Banner */
    @PutMapping("/{id}/enable")
    public Result<Banner> enable(@PathVariable Long id) {
        return Result.success(bannerService.changeBannerStatus(id, true));
    }

    /** 停用 Banner（游客端的 /api/banner/list 就查不到它了） */
    @PutMapping("/{id}/disable")
    public Result<Banner> disable(@PathVariable Long id) {
        return Result.success(bannerService.changeBannerStatus(id, false));
    }

    /** 删除 Banner */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.deleteBanner(id);
        return Result.success();
    }

    /** 上传 Banner 图片：multipart/form-data，字段名 file */
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        return Result.success(bannerService.uploadBannerImage(file));
    }
}