package com.onlineedu.service;

import com.onlineedu.dto.TeacherApplyRequest;
import com.onlineedu.entity.TeacherApply;

public interface TeacherService {

    /** 提交教师身份申请 */
    void apply(Long userId, TeacherApplyRequest request);

    /** 查询我的教师申请（从未申请过时返回 null） */
    TeacherApply myApply(Long userId);
}