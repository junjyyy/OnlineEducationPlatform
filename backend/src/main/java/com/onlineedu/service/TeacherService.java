package com.onlineedu.service;

import com.onlineedu.dto.PageResult;
import com.onlineedu.dto.TeacherApplyRequest;
import com.onlineedu.dto.TeacherApplyVO;
import com.onlineedu.entity.TeacherApply;

public interface TeacherService {

    /** 提交教师身份申请 */
    void apply(Long userId, TeacherApplyRequest request);

    /** 查询我的教师申请（从未申请过时返回 null） */
    TeacherApply myApply(Long userId);

    /** 管理员：分页查询教师申请（status 为 null 查全部，0待审 1通过 2驳回） */
    PageResult<TeacherApplyVO> pageApplies(long current, long size, Integer status);

    /** 管理员：审核通过申请，同时把申请人的角色改为 TEACHER */
    void approve(Long applyId, String auditRemark);

    /** 管理员：驳回申请（必须填写原因），不修改用户角色 */
    void reject(Long applyId, String auditRemark);
}