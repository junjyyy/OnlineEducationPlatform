package com.onlineedu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlineedu.dto.AdminOrderVO;
import com.onlineedu.dto.ClassStudentVO;
import com.onlineedu.dto.MyCourseVO;
import com.onlineedu.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 查询"我的课程"：订单表 JOIN 课程表，只取已支付的
     * 顺序：最近购买的在前
     */
    @Select("""
            SELECT c.*,
                   o.amount   AS paid_amount,
                   o.pay_time AS pay_time
            FROM orders o
            INNER JOIN course c ON c.id = o.course_id
            WHERE o.user_id = #{userId}
              AND o.status = 1
            ORDER BY o.pay_time DESC, o.id DESC
            """)
    List<MyCourseVO> selectMyCourses(@Param("userId") Long userId);

    /**
     * 班级学生名单：谁买了这门课 + 学习情况 + 成绩
     * ★ 主表是 orders（买了课才算学生），所以这条 SQL 放在 OrderMapper 里
     */
    @Select("""
            SELECT o.user_id AS student_id,
                   u.nickname,
                   u.phone,
                   u.avatar,
                   o.pay_time,
                   (SELECT COUNT(*) FROM course_video v
                     WHERE v.course_id = o.course_id)              AS total_videos,
                   COUNT(r.id)                                     AS studied_count,
                   COALESCE(SUM(CASE WHEN r.progress >= 90
                                     THEN 1 ELSE 0 END), 0)        AS finished_count,
                   COALESCE(ROUND(SUM(r.progress)
                             / NULLIF((SELECT COUNT(*) FROM course_video v2
                                        WHERE v2.course_id = o.course_id), 0)), 0)
                                                                   AS avg_progress,
                   COALESCE(SUM(r.watched_seconds), 0)             AS watched_seconds,
                   MAX(r.update_time)                              AS last_study_time,
                   g.score,
                   g.comment,
                   g.update_time                                   AS grade_time
            FROM orders o
            INNER JOIN `user` u         ON u.id = o.user_id
            LEFT  JOIN study_record r   ON r.user_id  = o.user_id
                                       AND r.course_id = o.course_id
            LEFT  JOIN course_grade g   ON g.course_id  = o.course_id
                                       AND g.student_id = o.user_id
            WHERE o.course_id = #{courseId}
              AND o.status = 1
            GROUP BY o.id, u.nickname, u.phone, u.avatar, o.pay_time,
                     g.score, g.comment, g.update_time
            ORDER BY o.pay_time DESC, o.id DESC
            """)
    List<ClassStudentVO> selectClassStudents(@Param("courseId") Long courseId);

    /**
     * 管理员分页查订单：
     * - status 为 null 查全部状态；传了才按状态筛
     * - keyword 为 null 不搜索；否则在订单号 / 课程标题 / 学员昵称里模糊匹配
     * - 用 LEFT JOIN 保留历史订单，不因关联数据缺失而丢行
     */
    @Select("""
            SELECT o.*,
                   u.nickname AS student_name,
                   u.phone    AS student_phone,
                   c.title    AS course_title,
                   t.nickname AS teacher_name,
                   c.status   AS course_status
            FROM orders o
            LEFT JOIN `user` u ON u.id = o.user_id
            LEFT JOIN course c ON c.id = o.course_id
            LEFT JOIN `user` t ON t.id = c.teacher_id
            WHERE (#{status} IS NULL OR o.status = #{status})
              AND (#{keyword} IS NULL
                   OR o.order_no LIKE CONCAT('%', #{keyword}, '%')
                   OR c.title    LIKE CONCAT('%', #{keyword}, '%')
                   OR u.nickname LIKE CONCAT('%', #{keyword}, '%'))
            ORDER BY o.create_time DESC, o.id DESC
            """)
    IPage<AdminOrderVO> selectAdminOrderPage(Page<AdminOrderVO> page,
                                             @Param("status") Integer status,
                                             @Param("keyword") String keyword);

    /** 管理员查单个订单详情（同列表的字段，只是多一个 id 条件） */
    @Select("""
            SELECT o.*,
                   u.nickname AS student_name,
                   u.phone    AS student_phone,
                   c.title    AS course_title,
                   t.nickname AS teacher_name,
                   c.status   AS course_status
            FROM orders o
            LEFT JOIN `user` u ON u.id = o.user_id
            LEFT JOIN course c ON c.id = o.course_id
            LEFT JOIN `user` t ON t.id = c.teacher_id
            WHERE o.id = #{id}
            """)
    AdminOrderVO selectAdminOrderById(@Param("id") Long id);
}