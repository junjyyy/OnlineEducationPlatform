package com.onlineedu.controller;

import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.dto.*;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.CourseCategory;
import com.onlineedu.service.CourseCategoryService;
import com.onlineedu.service.CourseService;
import com.onlineedu.service.OrderService;
import com.onlineedu.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 管理员端接口：类上贴 @RequireRole("ADMIN")，整个类只有管理员能访问
 */
@RequireRole("ADMIN")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TeacherService teacherService;
    private final CourseService courseService;
    private final CourseCategoryService courseCategoryService;
    private final OrderService orderService;

    /** 教师申请列表（分页，可按状态筛选） */
    @GetMapping("/teacher-applies")
    public Result<PageResult<TeacherApplyVO>> teacherApplies(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status) {
        return Result.success(teacherService.pageApplies(current, size, status));
    }

    /** 审核通过：请求体可以为空 {}，也可以带 auditRemark */
    @PutMapping("/teacher-applies/{id}/approve")
    public Result<Void> approve(@PathVariable Long id,
                                @RequestBody(required = false) @Valid TeacherAuditRequest request) {
        teacherService.approve(id, request == null ? null : request.getAuditRemark());
        return Result.success();
    }

    /** 审核驳回：请求体 {"auditRemark":"驳回原因"} */
    @PutMapping("/teacher-applies/{id}/reject")
    public Result<Void> reject(@PathVariable Long id,
                               @RequestBody @Valid TeacherAuditRequest request) {
        teacherService.reject(id, request.getAuditRemark());
        return Result.success();
    }

    /** 管理员查看全部课程（分页，可按状态/标题关键词筛选） */
    @GetMapping("/courses")
    public Result<PageResult<AdminCourseVO>> courses(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(courseService.pageAdminCourses(current, size, status, keyword));
    }

    /** 审核通过课程：只有待审核(0)的课能通过，通过后变为已上架(1) */
    @PutMapping("/courses/{id}/approve")
    public Result<Course> approveCourse(@PathVariable Long id) {
        return Result.success(courseService.approveCourse(id));
    }

    /** 审核驳回课程：必须填写原因，驳回后状态为 2、原因写入 auditRemark */
    @PutMapping("/courses/{id}/reject")
    public Result<Course> rejectCourse(@PathVariable Long id,
                                       @RequestBody @Valid CourseAuditRequest request) {
        return Result.success(courseService.rejectCourse(id, request.getAuditRemark()));
    }

    /** 管理员查看所有课程分类（按 sort 升序） */
    @GetMapping("/categories")
    public Result<List<CourseCategory>> categories() {
        return Result.success(courseCategoryService.listAll());
    }

    /** 新增分类：请求体 {"name":"数据分析","sort":5} */
    @PostMapping("/categories")
    public Result<CourseCategory> createCategory(@RequestBody @Valid CategoryRequest request) {
        return Result.success(courseCategoryService.createCategory(request));
    }

    /** 修改分类：请求体 {"name":"Java开发","sort":1} */
    @PutMapping("/categories/{id}")
    public Result<CourseCategory> updateCategory(@PathVariable Long id,
                                                 @RequestBody @Valid CategoryRequest request) {
        return Result.success(courseCategoryService.updateCategory(id, request));
    }

    /** 删除分类：分类下还有课程时会报错 */
    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        courseCategoryService.deleteCategory(id);
        return Result.success();
    }

    /** 管理员查看订单列表：分页 + 可选状态/关键词筛选 */
    @GetMapping("/orders")
    public Result<PageResult<AdminOrderVO>> orders(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(orderService.pageAdminOrders(current, size, status, keyword));
    }

    /** 管理员查看单个订单详情 */
    @GetMapping("/orders/{id}")
    public Result<AdminOrderVO> orderDetail(@PathVariable Long id) {
        return Result.success(orderService.getAdminOrderDetail(id));
    }

    /** 管理员退款：只有已支付订单能退，退款后状态变为已退款(3) */
    @PutMapping("/orders/{id}/refund")
    public Result<AdminOrderVO> refundOrder(@PathVariable Long id,
                                            @RequestBody @Valid RefundRequest request) {
        return Result.success(orderService.refundOrder(id, request.getRefundReason()));
    }

    /** 管理员：把已上架课程设为热门推荐 */
    @PutMapping("/courses/{id}/hot")
    public Result<Course> markHot(@PathVariable Long id) {
        return Result.success(courseService.markCourseHot(id));
    }

    /** 管理员：取消课程的热门推荐 */
    @DeleteMapping("/courses/{id}/hot")
    public Result<Course> unmarkHot(@PathVariable Long id) {
        return Result.success(courseService.unmarkCourseHot(id));
    }
}