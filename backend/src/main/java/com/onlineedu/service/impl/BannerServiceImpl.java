package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.config.FileConfig;
import com.onlineedu.dto.BannerRequest;
import com.onlineedu.entity.Banner;
import com.onlineedu.mapper.BannerMapper;
import com.onlineedu.service.BannerService;
import com.onlineedu.util.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerMapper bannerMapper;
    private final FileConfig fileConfig;

    @Override
    public List<Banner> listEnabled() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)             // 只返回启用状态
                .orderByAsc(Banner::getSort)          // sort 越小越靠前
                .orderByAsc(Banner::getId));          // sort 相同时按 id 稳定排序
    }

    @Override
    public List<Banner> listAll() {
        // 管理员看全部，不加 status 条件
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .orderByAsc(Banner::getSort)
                .orderByAsc(Banner::getId));
    }

    @Override
    public Banner createBanner(BannerRequest request) {
        Banner banner = new Banner();
        banner.setTitle(request.getTitle().trim());
        banner.setImageUrl(request.getImageUrl().trim());
        banner.setLinkUrl(StringUtils.hasText(request.getLinkUrl())
                ? request.getLinkUrl().trim() : null);
        banner.setSort(request.getSort());
        banner.setStatus(1);                          // 新建默认启用

        LocalDateTime now = LocalDateTime.now();
        banner.setCreateTime(now);
        banner.setUpdateTime(now);
        bannerMapper.insert(banner);
        return banner;
    }

    @Override
    public Banner updateBanner(Long id, BannerRequest request) {
        if (id == null || id <= 0) {
            throw new BusinessException("Banner 不存在");
        }
        Banner existing = bannerMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("Banner 不存在");
        }

        // ★ 用 UpdateWrapper 显式 set：跳转地址可以被清空成 null，
        //   updateById 会跳过 null 字段，清不掉
        String linkUrl = StringUtils.hasText(request.getLinkUrl())
                ? request.getLinkUrl().trim() : null;

        bannerMapper.update(null, new LambdaUpdateWrapper<Banner>()
                .eq(Banner::getId, id)
                .set(Banner::getTitle, request.getTitle().trim())
                .set(Banner::getImageUrl, request.getImageUrl().trim())
                .set(Banner::getLinkUrl, linkUrl)
                .set(Banner::getSort, request.getSort())
                .set(Banner::getUpdateTime, LocalDateTime.now()));

        return bannerMapper.selectById(id);
    }

    @Override
    public Banner changeBannerStatus(Long id, boolean enabled) {
        if (id == null || id <= 0) {
            throw new BusinessException("Banner 不存在");
        }
        Banner existing = bannerMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("Banner 不存在");
        }

        int targetStatus = enabled ? 1 : 0;
        if (existing.getStatus() != null && existing.getStatus() == targetStatus) {
            throw new BusinessException(enabled ? "该 Banner 已是启用状态" : "该 Banner 已停用");
        }

        Banner patch = new Banner();
        patch.setId(id);
        patch.setStatus(targetStatus);
        patch.setUpdateTime(LocalDateTime.now());
        bannerMapper.updateById(patch);
        return bannerMapper.selectById(id);
    }

    @Override
    public void deleteBanner(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Banner 不存在");
        }
        Banner existing = bannerMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("Banner 不存在");
        }

        // 先删库
        bannerMapper.deleteById(id);

        // 再尝试删磁盘上的图片：只删本系统上传的、且没有别的 Banner 还在用的那张
        Long stillUsed = bannerMapper.selectCount(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getImageUrl, existing.getImageUrl()));
        if (stillUsed != null && stillUsed == 0) {
            // 种子数据的 /images/bannerX.jpg 不是上传目录的路径，deleteByUrl 会返回 false，不会误删
            FileUtil.deleteByUrl(existing.getImageUrl(),
                    fileConfig.getUploadDir(), fileConfig.getAccessPrefix());
        }
    }

    @Override
    public String uploadBannerImage(MultipartFile file) {
        // 复用头像的图片规则：白名单 + 2MB + UUID 重命名，存到 uploads/banner/
        return FileUtil.saveImage(file, "banner",
                fileConfig.getUploadDir(), fileConfig.getAccessPrefix());
    }
}