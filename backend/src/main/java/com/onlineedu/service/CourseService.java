package com.onlineedu.service;

import com.onlineedu.dto.*;
import com.onlineedu.entity.Course;

import java.util.List;

public interface CourseService {

    /**
     * 查询已上架课程，可按分类筛选、按标题模糊搜索
     *
     * @param categoryId 分类 id，null 表示不筛选
     * @param keyword    搜索关键词，null 或空串表示不搜索
     */
    List<Course> listPublished(Long categoryId, String keyword);

    /**
     * 分页查询已上架课程
     *
     * @param current    页码，从 1 开始
     * @param size       每页条数
     * @param categoryId 分类 id，null 表示不筛选
     * @param keyword    搜索关键词，null 或空串表示不搜索
     */
    PageResult<Course> pagePublished(long current, long size, Long categoryId, String keyword);

    /** 课程详情（含老师信息、分类名） */
    /** 课程详情；userId 可为 null（游客） */
    CourseDetailVO detail(Long id, Long userId);

    /** 首页热门课程（最多 limit 门） */
    List<Course> listHot(int limit);

    /**
     * 分页查询某个老师的课程（老师看自己全部状态的课程）
     *
     * @param teacherId 老师 id（从登录态取，不信任前端）
     * @param status    课程状态，null 表示看全部
     */
    PageResult<Course> pageMyCourses(long current, long size, Long teacherId, Integer status);

    /** 老师创建课程（创建后状态固定为 0 待审核） */
    Course createCourse(Long teacherId, CourseCreateRequest request);

    /** 老师修改自己的课程（会校验归属；已上架课程修改后退回待审核） */
    Course updateCourse(Long teacherId, Long courseId, CourseUpdateRequest request);

    /** 老师下架自己的课程（只允许从"已上架"下架；不能自己上架） */
    Course offShelfCourse(Long teacherId, Long courseId);

    /** 老师删除自己的课程（只能删没有任何订单的课；有订单的只能下架） */
    void deleteCourse(Long teacherId, Long courseId);

    /** 管理员：分页查全部课程（可按状态、标题关键词筛选） */
    PageResult<AdminCourseVO> pageAdminCourses(long current, long size, Integer status, String keyword);

    /** 管理员：审核通过待审核课程，状态改为已上架 */
    Course approveCourse(Long courseId);

    /** 管理员：驳回待审核课程，状态改为已下架并记录驳回原因 */
    Course rejectCourse(Long courseId, String auditRemark);

    /** 管理员：把已上架课程设为热门推荐（只改 isHot，不改 status，不退回审核） */
    Course markCourseHot(Long courseId);

    /** 管理员：取消课程的热门推荐（不限制课程状态，方便清理已下架课程的热门标签） */
    Course unmarkCourseHot(Long courseId);
}