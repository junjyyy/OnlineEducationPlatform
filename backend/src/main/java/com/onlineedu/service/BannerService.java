package com.onlineedu.service;

import com.onlineedu.dto.BannerRequest;
import com.onlineedu.entity.Banner;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface BannerService {

    /** 首页轮播图列表（只返回启用的，按 sort 升序） */
    List<Banner> listEnabled();

    /** 管理员：查看全部 Banner（含已停用的） */
    List<Banner> listAll();

    /** 管理员：新增 Banner（默认启用） */
    Banner createBanner(BannerRequest request);

    /** 管理员：修改 Banner 的标题、图片、跳转地址、排序号（不改启用状态） */
    Banner updateBanner(Long id, BannerRequest request);

    /** 管理员：启用 / 停用 Banner */
    Banner changeBannerStatus(Long id, boolean enabled);

    /** 管理员：删除 Banner（上传的图片没人引用时一并清理磁盘文件） */
    void deleteBanner(Long id);

    /** 管理员：上传 Banner 图片，返回图片访问地址 */
    String uploadBannerImage(MultipartFile file);
}