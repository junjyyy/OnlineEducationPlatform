package com.onlineedu.controller;

import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.dto.*;
import com.onlineedu.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理员端统计接口：只读，给前端图表提供数据
 */
@RequireRole("ADMIN")
@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final StatsService statsService;

    /** 统计概览：KPI 卡片 */
    @GetMapping("/overview")
    public Result<OverviewVO> overview() {
        return Result.success(statsService.overview());
    }

    /** 课程分类分布：饼图用 */
    @GetMapping("/course-distribution")
    public Result<List<CategoryStatVO>> courseDistribution() {
        return Result.success(statsService.courseDistribution());
    }

    /** 学习数据统计 */
    @GetMapping("/learning")
    public Result<LearningStatsVO> learning() {
        return Result.success(statsService.learningStats());
    }

    /** 注册趋势：最近 N 天（默认 30，范围 1~365），按日期升序 */
    @GetMapping("/register-trend")
    public Result<List<RegisterTrendVO>> registerTrend(
            @RequestParam(defaultValue = "30") int days) {
        return Result.success(statsService.registerTrend(days));
    }

    /** 营收趋势：最近 N 天（默认 30，范围 1~365），按日期升序 */
    @GetMapping("/revenue-trend")
    public Result<List<RevenueTrendVO>> revenueTrend(
            @RequestParam(defaultValue = "30") int days) {
        return Result.success(statsService.revenueTrend(days));
    }
}