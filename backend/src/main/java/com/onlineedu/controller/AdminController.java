package com.onlineedu.controller;

import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.dto.PageResult;
import com.onlineedu.dto.TeacherApplyVO;
import com.onlineedu.dto.TeacherAuditRequest;
import com.onlineedu.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端接口：类上贴 @RequireRole("ADMIN")，整个类只有管理员能访问
 */
@RequireRole("ADMIN")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TeacherService teacherService;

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
}