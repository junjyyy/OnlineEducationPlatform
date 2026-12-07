package com.onlineedu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 教师身份申请请求
 * 注意：没有 userId —— 申请谁只能由 token 决定
 */
@Data
public class TeacherApplyRequest {

    @NotBlank(message = "真实姓名不能为空")
    @Size(max = 50, message = "真实姓名最多 50 个字")
    private String realName;

    @Size(max = 500, message = "资质证明地址过长")
    private String certificate;

    @Size(max = 1000, message = "个人简介最多 1000 个字")
    private String description;
}