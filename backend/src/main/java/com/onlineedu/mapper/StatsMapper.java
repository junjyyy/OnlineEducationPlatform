package com.onlineedu.mapper;

import com.onlineedu.dto.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计查询专用 Mapper
 * ★ 不继承 BaseMapper：它没有对应的单张表，只是一组跨表的聚合 SQL
 */
@Mapper
public interface StatsMapper {

    /** 管理端概览：一条 SQL 查出全部 KPI（每条子查询只返回一个数） */
    @Select("""
            SELECT
                (SELECT COUNT(*) FROM `user`)                                  AS user_count,
                (SELECT COUNT(*) FROM `user` WHERE role = 'STUDENT')           AS student_count,
                (SELECT COUNT(*) FROM `user` WHERE role = 'TEACHER')           AS teacher_count,
                (SELECT COUNT(*) FROM course)                                  AS course_count,
                (SELECT COUNT(*) FROM course WHERE status = 1)                 AS published_course_count,
                (SELECT COUNT(*) FROM course WHERE status = 0)                 AS pending_course_count,
                (SELECT COUNT(*) FROM course WHERE status = 2)                 AS offline_course_count,
                (SELECT COUNT(*) FROM orders WHERE status = 1)                 AS paid_order_count,
                (SELECT COALESCE(SUM(amount), 0) FROM orders WHERE status = 1) AS total_revenue,
                (SELECT COUNT(*) FROM study_record)                            AS study_record_count,
                (SELECT COUNT(*) FROM study_record WHERE progress >= 90)       AS finished_record_count
            """)
    OverviewVO selectOverview();

    /**
     * 课程分类分布：从分类表出发 LEFT JOIN 课程表，
     * 所以没有课程的分类也会出现（course_count = 0）
     */
    @Select("""
            SELECT cat.name   AS category_name,
                   COUNT(co.id) AS course_count
            FROM course_category cat
            LEFT JOIN course co ON co.category_id = cat.id
            GROUP BY cat.id, cat.name, cat.sort
            ORDER BY cat.sort ASC, cat.id ASC
            """)
    List<CategoryStatVO> selectCategoryStats();

    /** 学习数据：全表聚合，空表时用 COALESCE 给 0，避免返回 null */
    @Select("""
            SELECT
                COUNT(*)                                               AS study_record_count,
                COALESCE(SUM(CASE WHEN progress >= 90 THEN 1 ELSE 0 END), 0)
                                                                       AS finished_record_count,
                COUNT(DISTINCT user_id)                                AS learning_student_count,
                COALESCE(SUM(watched_seconds), 0)                      AS total_watched_seconds,
                COALESCE(ROUND(AVG(progress), 1), 0)                   AS avg_progress
            FROM study_record
            """)
    LearningStatsVO selectLearningStats();

    /**
     * 注册趋势：按天统计新注册人数
     * 只返回“有数据的日期”，没有注册的日期由 Service 补 0
     */
    @Select("""
            SELECT DATE(create_time) AS date,
                   COUNT(*) AS register_count
            FROM `user`
            WHERE create_time >= #{start} AND create_time < #{end}
            GROUP BY DATE(create_time)
            ORDER BY date ASC
            """)
    List<RegisterTrendVO> selectRegisterTrend(@Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);

    /**
     * 营收趋势：按“支付日期”统计订单数和金额，只算 status=1（已支付未退款）
     * 只返回“有数据的日期”，没有支付记录的日期由 Service 补 0
     */
    @Select("""
            SELECT DATE(pay_time) AS date,
                   COUNT(*) AS order_count,
                   COALESCE(SUM(amount), 0) AS amount
            FROM orders
            WHERE status = 1
              AND pay_time >= #{start} AND pay_time < #{end}
            GROUP BY DATE(pay_time)
            ORDER BY date ASC
            """)
    List<RevenueTrendVO> selectRevenueTrend(@Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);
}