package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.TeacherApplyRequest;
import com.onlineedu.entity.TeacherApply;
import com.onlineedu.entity.User;
import com.onlineedu.mapper.TeacherApplyMapper;
import com.onlineedu.mapper.UserMapper;
import com.onlineedu.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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

        // ⑤ 已有记录，按状态分三种情况
        if (existing.getStatus() == TeacherApply.STATUS_PENDING) {
            throw new BusinessException("您已提交过申请，请等待审核");
        }
        if (existing.getStatus() == TeacherApply.STATUS_APPROVED) {
            // 理论到不了（通过后 role 已改成 TEACHER，第②步就拦了），防御性兜底
            throw new BusinessException("您已是教师身份，无需申请");
        }

        // ⑥ 被驳回过：允许重新申请，复用原来的那条记录（不新增，id 不变）
        TeacherApply patch = new TeacherApply();
        patch.setId(existing.getId());
        patch.setRealName(request.getRealName().trim());
        patch.setCertificate(request.getCertificate());
        patch.setDescription(request.getDescription());
        patch.setStatus(TeacherApply.STATUS_PENDING);
        patch.setAuditRemark(null);   // 清空旧的驳回原因
        patch.setAuditTime(null);     // 清空旧的审核时间
        patch.setUpdateTime(now);
        teacherApplyMapper.updateById(patch);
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
}