package com.onlineedu.dto;

import com.onlineedu.entity.TeacherApply;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员查看教师申请时用的视图对象
 * 在申请单全部字段的基础上，多带申请人（user 表）的 4 个字段
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TeacherApplyVO extends TeacherApply {

    /** 申请人昵称 */
    private String nickname;

    /** 申请人手机号（查询后由 Service 脱敏） */
    private String phone;

    /** 申请人当前角色：STUDENT / TEACHER */
    private String userRole;

    /** 申请人账号状态：1 正常 / 0 禁用 */
    private Integer userStatus;
}