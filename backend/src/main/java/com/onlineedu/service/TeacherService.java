package com.onlineedu.service;

import com.onlineedu.dto.TeacherApplyRequest;

public interface TeacherService {

    /** 提交教师身份申请 */
    void apply(Long userId, TeacherApplyRequest request);
}