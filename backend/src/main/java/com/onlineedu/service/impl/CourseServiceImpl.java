package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.*;
import com.onlineedu.entity.*;
import com.onlineedu.mapper.*;
import com.onlineedu.service.CourseService;
import com.onlineedu.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final PurchaseService purchaseService;
    private final CourseCategoryMapper courseCategoryMapper;
    private final OrderMapper orderMapper;
    private final CourseVideoMapper courseVideoMapper;
    private final CourseMaterialMapper courseMaterialMapper;
    private final StudyRecordMapper studyRecordMapper;

    @Override
    public List<Course> listPublished(Long categoryId, String keyword) {
        return courseMapper.selectList(buildWrapper(categoryId, keyword));
    }

    @Override
    public PageResult<Course> pagePublished(long current, long size, Long categoryId, String keyword) {
        Page<Course> page = new Page<>(current, size);
        courseMapper.selectPage(page, buildWrapper(categoryId, keyword));
        return PageResult.of(page);
    }

    @Override
    public CourseDetailVO detail(Long id, Long userId) {
        // id 可能是负数或 null，先挡掉
        if (id == null || id <= 0) {
            throw new BusinessException("课程不存在");
        }

        CourseDetailVO vo = courseMapper.selectDetailById(id);

        // 正常规则查     只查上架的
        if (vo != null) {
            return vo;
        }

        // 第二步：上架的查不到 → 可能是下架了。只有"买过的人"才允许再查一次
        if (userId != null && purchaseService.hasPurchased(userId, id)) {
            CourseDetailVO offShelf = courseMapper.selectDetailByIdIgnoreStatus(id);
            if (offShelf != null) {
                offShelf.setOffShelf(true);   // 告诉前端：课是你的，但它下架了
                return offShelf;
            }
        }

        // 第三步：既没上架，也没买过（或根本不存在）→ 统一一个提示
        throw new BusinessException("课程不存在或已下架");

    }

    @Override
    public List<Course> listHot(int limit) {
        // 用分页插件"只取第 1 页、每页 limit 条"，等价于 LIMIT limit
        Page<Course> page = new Page<>(1, limit);

        courseMapper.selectPage(page, new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, 1)        // 只要已上架的
                .eq(Course::getIsHot, 1)         // 只要标了热门的
                .orderByDesc(Course::getCreateTime)
                .orderByDesc(Course::getId));    // 兜底唯一键，防止同时间课程顺序抖动

        return page.getRecords();
    }

    @Override
    public PageResult<Course> pageMyCourses(long current, long size, Long teacherId, Integer status) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getTeacherId, teacherId);       // 只查这一个老师的
        wrapper.eq(status != null, Course::getStatus, status); // 传了状态才筛，不传看全部
        wrapper.orderByDesc(Course::getCreateTime)
                .orderByDesc(Course::getId);               // 兜底唯一键

        Page<Course> page = new Page<>(current, size);
        courseMapper.selectPage(page, wrapper);
        return PageResult.of(page);
    }

    @Override
    public Course createCourse(Long teacherId, CourseCreateRequest request) {

        // ① 分类必须真实存在，否则会插出一条"野课程"（表上没外键，MySQL 不拦）
        CourseCategory category = courseCategoryMapper.selectById(request.getCategoryId());
        if (category == null) {
            throw new BusinessException("课程分类不存在");
        }

        // ② 组装课程对象
        Course course = new Course();
        course.setTeacherId(teacherId);            // ★ 从登录态取，前端传不进来
        course.setCategoryId(request.getCategoryId());
        course.setTitle(request.getTitle().trim());
        course.setCover(request.getCover());
        course.setPrice(request.getPrice());
        course.setDescription(request.getDescription());
        course.setStatus(0);                       // ★ 一律待审核，老师无权自己上架
        course.setIsHot(0);                        // ★ 热门只能管理员标

        LocalDateTime now = LocalDateTime.now();
        course.setCreateTime(now);
        course.setUpdateTime(now);

        courseMapper.insert(course);
        return course;                             // 返回带 id 的课程，前端好跳详情
    }

    @Override
    public Course updateCourse(Long teacherId, Long courseId, CourseUpdateRequest request) {

        // ① 先查：课程必须存在
        Course existing = courseMapper.selectById(courseId);
        if (existing == null) {
            throw new BusinessException("课程不存在");
        }

        // ② 再比对归属：只能改自己的课（防水平越权）
        if (!existing.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作该课程");
        }

        // ③ 改分类时，分类必须真实存在（表上没外键，得自己查）
        if (request.getCategoryId() != null) {
            CourseCategory category = courseCategoryMapper.selectById(request.getCategoryId());
            if (category == null) {
                throw new BusinessException("课程分类不存在");
            }
        }

        // ④ 组装补丁对象：只放允许改的字段
        Course patch = new Course();
        patch.setId(courseId);
        patch.setCategoryId(request.getCategoryId());   // null 则不改
        patch.setTitle(request.getTitle());
        patch.setCover(request.getCover());
        patch.setPrice(request.getPrice());
        patch.setDescription(request.getDescription());

        // ⑤ 状态规则：不属于待审核(0)的课，内容一改就重新进入待审核
        //    已上架(1)：内容变了必须重新审
        //    已下架/被驳回(2)：修改后视为重新提交审核
        //    待审核(0)：保持待审核
        boolean needResubmit = existing.getStatus() == null || existing.getStatus() != 0;
        if (needResubmit) {
            patch.setStatus(0);
        }
        patch.setUpdateTime(LocalDateTime.now());
        courseMapper.updateById(patch);

        if (needResubmit) {
            // ★ updateById 会跳过 null 字段；清空上一轮审核信息必须用 Wrapper 显式 set(null)
            courseMapper.update(null,
                    new LambdaUpdateWrapper<Course>()
                            .eq(Course::getId, courseId)
                            .set(Course::getAuditRemark, null)
                            .set(Course::getAuditTime, null));
        }

        // ⑥ 返回改完的最新数据
        return courseMapper.selectById(courseId);
    }

    @Override
    public Course offShelfCourse(Long teacherId, Long courseId) {

        // ① 课程必须存在
        Course existing = courseMapper.selectById(courseId);
        if (existing == null) {
            throw new BusinessException("课程不存在");
        }

        // ② 只能下架自己的课（防水平越权）
        if (!existing.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作该课程");
        }

        // ③ 状态机校验：只有"已上架"才能下架
        if (existing.getStatus() == null || existing.getStatus() == 0) {
            throw new BusinessException("待审核的课程还未上架，无需下架");
        }
        if (existing.getStatus() == 2) {
            throw new BusinessException("该课程已是下架状态");
        }

        // ④ 只改 status 和 update_time，其它字段一律不动
        Course patch = new Course();
        patch.setId(courseId);
        patch.setStatus(2);
        patch.setUpdateTime(LocalDateTime.now());
        courseMapper.updateById(patch);

        return courseMapper.selectById(courseId);
    }

    @Override
    @Transactional
    public void deleteCourse(Long teacherId, Long courseId) {

        // ① 课程必须存在
        Course existing = courseMapper.selectById(courseId);
        if (existing == null) {
            throw new BusinessException("课程不存在");
        }

        // ② 只能删自己的课
        if (!existing.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作该课程");
        }

        // ③ 有订单记录的课，一律不许物理删除（账不能消失）
        Long orderCount = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getCourseId, courseId)
        );
        if (orderCount != null && orderCount > 0) {
            throw new BusinessException("该课程已有订单记录，只能下架，不能删除");
        }

        // ④ 先清子表，再删主表（顺序不能反：反了以后就找不到自己删过哪些了）
        courseVideoMapper.delete(
                new LambdaQueryWrapper<CourseVideo>()
                        .eq(CourseVideo::getCourseId, courseId));
        courseMaterialMapper.delete(
                new LambdaQueryWrapper<CourseMaterial>()
                        .eq(CourseMaterial::getCourseId, courseId));
        studyRecordMapper.delete(
                new LambdaQueryWrapper<StudyRecord>()
                        .eq(StudyRecord::getCourseId, courseId));

        // ⑤ 最后删课程本身
        courseMapper.deleteById(courseId);
    }

    @Override
    public PageResult<AdminCourseVO> pageAdminCourses(long current, long size,
                                                      Integer status, String keyword) {
        long safeCurrent = Math.max(current, 1);
        long safeSize = Math.min(Math.max(size, 1), 50);
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;

        Page<AdminCourseVO> page = new Page<>(safeCurrent, safeSize);
        courseMapper.selectAdminCoursePage(page, status, kw);
        return PageResult.of(page);
    }

    @Override
    public Course approveCourse(Long courseId) {
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("课程不存在");
        }
        Course existing = courseMapper.selectById(courseId);
        if (existing == null) {
            throw new BusinessException("课程不存在");
        }
        if (existing.getStatus() == null || existing.getStatus() != 0) {
            throw new BusinessException("该课程不在待审核状态，请勿重复操作");
        }

        LocalDateTime now = LocalDateTime.now();
        // 条件更新：WHERE 里带 status=0，两个管理员同时点“通过”只有一个能成功
        int rows = courseMapper.update(null,
                new LambdaUpdateWrapper<Course>()
                        .eq(Course::getId, courseId)
                        .eq(Course::getStatus, 0)
                        .set(Course::getStatus, 1)
                        .set(Course::getAuditRemark, null)
                        .set(Course::getAuditTime, now)
                        .set(Course::getUpdateTime, now));
        if (rows == 0) {
            throw new BusinessException("该课程不在待审核状态，请勿重复操作");
        }
        return courseMapper.selectById(courseId);
    }

    @Override
    public Course rejectCourse(Long courseId, String auditRemark) {
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("课程不存在");
        }
        if (!StringUtils.hasText(auditRemark)) {
            throw new BusinessException("驳回时必须填写原因");
        }
        String remark = auditRemark.trim();
        if (remark.length() > 255) {
            throw new BusinessException("审核备注最多 255 个字");
        }

        Course existing = courseMapper.selectById(courseId);
        if (existing == null) {
            throw new BusinessException("课程不存在");
        }
        if (existing.getStatus() == null || existing.getStatus() != 0) {
            throw new BusinessException("该课程不在待审核状态，请勿重复操作");
        }

        LocalDateTime now = LocalDateTime.now();
        int rows = courseMapper.update(null,
                new LambdaUpdateWrapper<Course>()
                        .eq(Course::getId, courseId)
                        .eq(Course::getStatus, 0)
                        .set(Course::getStatus, 2)
                        .set(Course::getAuditRemark, remark)
                        .set(Course::getAuditTime, now)
                        .set(Course::getUpdateTime, now));
        if (rows == 0) {
            throw new BusinessException("该课程不在待审核状态，请勿重复操作");
        }
        return courseMapper.selectById(courseId);
    }

    @Override
    public Course markCourseHot(Long courseId) {
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("课程不存在");
        }
        Course existing = courseMapper.selectById(courseId);
        if (existing == null) {
            throw new BusinessException("课程不存在");
        }
        // 只有已上架的课程才能被推荐给学生
        if (existing.getStatus() == null || existing.getStatus() != 1) {
            throw new BusinessException("只有已上架的课程才能设为热门推荐");
        }
        if (existing.getIsHot() != null && existing.getIsHot() == 1) {
            throw new BusinessException("该课程已是热门推荐");
        }

        // 只改 isHot 和 updateTime：不碰 status，所以不会把课打回待审核
        Course patch = new Course();
        patch.setId(courseId);
        patch.setIsHot(1);
        patch.setUpdateTime(LocalDateTime.now());
        courseMapper.updateById(patch);
        return courseMapper.selectById(courseId);
    }

    @Override
    public Course unmarkCourseHot(Long courseId) {
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("课程不存在");
        }
        Course existing = courseMapper.selectById(courseId);
        if (existing == null) {
            throw new BusinessException("课程不存在");
        }
        // 取消热门不限制课程状态：已下架的课也能把旧的热门标签清掉
        if (existing.getIsHot() == null || existing.getIsHot() != 1) {
            throw new BusinessException("该课程不是热门推荐");
        }

        Course patch = new Course();
        patch.setId(courseId);
        patch.setIsHot(0);
        patch.setUpdateTime(LocalDateTime.now());
        courseMapper.updateById(patch);
        return courseMapper.selectById(courseId);
    }

    /**
     * 构造查询条件：所有"查课程"的地方共用，改一处即可全局生效
     */
    private LambdaQueryWrapper<Course> buildWrapper(Long categoryId, String keyword) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Course::getStatus, 1);     // 只要已上架的

        // 分类：传了才筛
        wrapper.eq(categoryId != null, Course::getCategoryId, categoryId);

        // 关键词：标题 或 简介 命中都算，整组加括号
        wrapper.and(StringUtils.hasText(keyword),
                w -> w.like(Course::getTitle, keyword)
                        .or()
                        .like(Course::getDescription, keyword));

        wrapper.orderByDesc(Course::getIsHot)
                .orderByDesc(Course::getCreateTime)
                .orderByDesc(Course::getId);   // ★ 兜底排序，见下面解释

        return wrapper;
    }
}