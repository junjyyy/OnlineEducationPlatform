package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.PageResult;
import com.onlineedu.dto.TeacherApplyRequest;
import com.onlineedu.dto.TeacherApplyVO;
import com.onlineedu.entity.TeacherApply;
import com.onlineedu.entity.User;
import com.onlineedu.mapper.TeacherApplyMapper;
import com.onlineedu.mapper.UserMapper;
import com.onlineedu.service.TeacherService;
import com.onlineedu.util.PhoneUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherApplyMapper teacherApplyMapper;
    private final UserMapper userMapper;

    @Override
    public void apply(Long userId, TeacherApplyRequest request) {
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        // ① 查当前用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // ② 已经是教师或管理员，不用申请
        if ("TEACHER".equals(user.getRole()) || "ADMIN".equals(user.getRole())) {
            throw new BusinessException("您已是教师身份，无需申请");
        }

        // ③ 查是否已有申请记录（uk_user 保证最多一条）
        TeacherApply existing = teacherApplyMapper.selectOne(
                new LambdaQueryWrapper<TeacherApply>()
                        .eq(TeacherApply::getUserId, userId));

        LocalDateTime now = LocalDateTime.now();

        if (existing == null) {
            // ④ 第一次申请：新增
            TeacherApply apply = new TeacherApply();
            apply.setUserId(userId);
            apply.setRealName(request.getRealName().trim());
            apply.setCertificate(request.getCertificate());
            apply.setDescription(request.getDescription());
            apply.setStatus(TeacherApply.STATUS_PENDING);
            apply.setCreateTime(now);
            apply.setUpdateTime(now);
            teacherApplyMapper.insert(apply);
            return;
        }

        // ⑤ 待审核的不能重复提交
        if (existing.getStatus() == TeacherApply.STATUS_PENDING) {
            throw new BusinessException("您已提交过申请，请等待审核");
        }

        // ⑥ 被驳回，或曾审核通过但现在已不是教师（身份被管理员收回）
        //    → 复用原记录重新申请，id 不变
        //    ★ 清空旧备注 / 审核时间必须用 UpdateWrapper 显式 set(..., null)；
        //      updateById 默认跳过 null 字段，写 null 等于“什么也没改”
        teacherApplyMapper.update(null,
                new LambdaUpdateWrapper<TeacherApply>()
                        .eq(TeacherApply::getId, existing.getId())
                        .set(TeacherApply::getRealName, request.getRealName().trim())
                        .set(TeacherApply::getCertificate, request.getCertificate())
                        .set(TeacherApply::getDescription, request.getDescription())
                        .set(TeacherApply::getStatus, TeacherApply.STATUS_PENDING)
                        .set(TeacherApply::getAuditRemark, null)
                        .set(TeacherApply::getAuditTime, null)
                        .set(TeacherApply::getUpdateTime, now));
    }

    @Override
    public TeacherApply myApply(Long userId) {
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        return teacherApplyMapper.selectOne(
                new LambdaQueryWrapper<TeacherApply>()
                        .eq(TeacherApply::getUserId, userId));
    }

    @Override
    public PageResult<TeacherApplyVO> pageApplies(long current, long size, Integer status) {
        // 和课程分页一样先兜底，防止负页码 / 超大每页
        long safeCurrent = Math.max(current, 1);
        long safeSize = Math.min(Math.max(size, 1), 50);

        IPage<TeacherApplyVO> page = teacherApplyMapper.selectApplyPage(
                new Page<>(safeCurrent, safeSize), status);

        // 手机号脱敏：管理端也只展示 139****1111
        for (TeacherApplyVO vo : page.getRecords()) {
            vo.setPhone(PhoneUtil.mask(vo.getPhone()));
        }
        return PageResult.of(page);
    }

    @Override
    @Transactional
    public void approve(Long applyId, String auditRemark) {
        if (applyId == null || applyId <= 0) {
            throw new BusinessException("申请不存在");
        }
        TeacherApply apply = teacherApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }
        if (apply.getStatus() == null || apply.getStatus() != TeacherApply.STATUS_PENDING) {
            throw new BusinessException("该申请已审核，请勿重复操作");
        }

        User applicant = userMapper.selectById(apply.getUserId());
        if (applicant == null) {
            throw new BusinessException("申请人不存在");
        }
        if ("ADMIN".equals(applicant.getRole())) {
            throw new BusinessException("管理员账号不能作为教师申请人");
        }

        LocalDateTime now = LocalDateTime.now();
        String remark = StringUtils.hasText(auditRemark) ? auditRemark.trim() : null;

        // ① 条件更新申请单：WHERE 里带 status=0，只有仍待审核的才能被改
        //    两个管理员同时点“通过”时，只有一个能把 1 行改成功，另一个得到 rows=0
        int rows = teacherApplyMapper.update(null,
                new LambdaUpdateWrapper<TeacherApply>()
                        .eq(TeacherApply::getId, applyId)
                        .eq(TeacherApply::getStatus, TeacherApply.STATUS_PENDING)
                        .set(TeacherApply::getStatus, TeacherApply.STATUS_APPROVED)
                        .set(TeacherApply::getAuditRemark, remark)
                        .set(TeacherApply::getAuditTime, now)
                        .set(TeacherApply::getUpdateTime, now));
        if (rows == 0) {
            throw new BusinessException("该申请已审核，请勿重复操作");
        }

        // ② 申请通过 → 申请人角色变为 TEACHER
        User patch = new User();
        patch.setId(applicant.getId());
        patch.setRole("TEACHER");
        patch.setUpdateTime(now);
        userMapper.updateById(patch);
        // ①② 在同一个 @Transactional 里：第②步如果失败，第①步的“通过”也会回滚
    }

    @Override
    public void reject(Long applyId, String auditRemark) {
        if (applyId == null || applyId <= 0) {
            throw new BusinessException("申请不存在");
        }
        if (!StringUtils.hasText(auditRemark)) {
            throw new BusinessException("驳回时必须填写原因");
        }
        String remark = auditRemark.trim();
        if (remark.length() > 255) {
            throw new BusinessException("审核备注最多 255 个字");
        }

        TeacherApply apply = teacherApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }
        if (apply.getStatus() == null || apply.getStatus() != TeacherApply.STATUS_PENDING) {
            throw new BusinessException("该申请已审核，请勿重复操作");
        }

        LocalDateTime now = LocalDateTime.now();
        int rows = teacherApplyMapper.update(null,
                new LambdaUpdateWrapper<TeacherApply>()
                        .eq(TeacherApply::getId, applyId)
                        .eq(TeacherApply::getStatus, TeacherApply.STATUS_PENDING)
                        .set(TeacherApply::getStatus, TeacherApply.STATUS_REJECTED)
                        .set(TeacherApply::getAuditRemark, remark)
                        .set(TeacherApply::getAuditTime, now)
                        .set(TeacherApply::getUpdateTime, now));
        if (rows == 0) {
            throw new BusinessException("该申请已审核，请勿重复操作");
        }
        // 驳回只改申请单，用户的 role 保持 STUDENT；修改资料后可以再次申请
    }
}