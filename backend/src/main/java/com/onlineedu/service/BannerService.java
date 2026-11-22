package com.onlineedu.service;

import com.onlineedu.entity.Banner;

import java.util.List;

public interface BannerService {

    /** 首页轮播图列表（只返回启用的，按 sort 升序） */
    List<Banner> listEnabled();
}