package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.entity.Banner;
import com.onlineedu.mapper.BannerMapper;
import com.onlineedu.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerMapper bannerMapper;

    @Override
    public List<Banner> listEnabled() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)             // 只返回启用状态
                .orderByAsc(Banner::getSort)          // sort 越小越靠前
                .orderByAsc(Banner::getId));          // 兜底唯一键，sort 相同时顺序稳定
    }
}