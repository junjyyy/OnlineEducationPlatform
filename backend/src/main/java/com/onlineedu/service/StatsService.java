package com.onlineedu.service;

import com.onlineedu.dto.*;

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

    /** 注册趋势：最近 days 天，每天一条数据，没有注册的日期补 0 */
    List<RegisterTrendVO> registerTrend(int days);

    /** 营收趋势：最近 days 天，每天一条数据，没有订单的日期补 0 */
    List<RevenueTrendVO> revenueTrend(int days);
}