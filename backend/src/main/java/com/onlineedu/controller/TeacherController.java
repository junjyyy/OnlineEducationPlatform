package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.dto.TeacherApplyRequest;
import com.onlineedu.entity.TeacherApply;
import com.onlineedu.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    /**
     * 提交教师身份申请
     * 只要求登录，不限制角色（学生也能用）
     */
    @PostMapping("/apply")
    public Result<Void> apply(@RequestBody @Valid TeacherApplyRequest request) {
        teacherService.apply(UserContext.getUserId(), request);
        return Result.success();
    }

    /**
     * 查询我的教师申请状态
     */
    @GetMapping("/my-apply")
    public Result<TeacherApply> myApply() {
        return Result.success(teacherService.myApply(UserContext.getUserId()));
    }
}