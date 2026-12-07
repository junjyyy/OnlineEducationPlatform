package com.onlineedu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师身份申请实体：对应数据库表 teacher_apply
 */
@Data
@TableName("teacher_apply")
public class TeacherApply {

    /** 审核状态：待审核 */
    public static final int STATUS_PENDING = 0;
    /** 审核状态：通过 */
    public static final int STATUS_APPROVED = 1;
    /** 审核状态：驳回 */
    public static final int STATUS_REJECTED = 2;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 申请用户编号 */
    private Long userId;

    /** 真实姓名 */
    private String realName;

    /** 资质证明图片地址 */
    private String certificate;

    /** 个人简介/教学经历 */
    private String description;

    /** 状态：0待审核 1通过 2驳回 */
    private Integer status;

    /** 审核备注（驳回原因） */
    private String auditRemark;

    /** 审核时间 */
    private LocalDateTime auditTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}