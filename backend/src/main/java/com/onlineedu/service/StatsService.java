package com.onlineedu.service;

import com.onlineedu.dto.CategoryStatVO;
import com.onlineedu.dto.LearningStatsVO;
import com.onlineedu.dto.OverviewVO;

import java.util.List;

/**
 * 管理端统计业务接口
 */
public interface StatsService {

    /** 统计概览（KPI 卡片） */
    OverviewVO overview();

    /** 课程分类分布 */
    List<CategoryStatVO> courseDistribution();

    /** 学习数据统计 */
    LearningStatsVO learningStats();
}