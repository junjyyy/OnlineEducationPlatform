package com.onlineedu.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改个人资料请求
 * 注意：这里故意没有 userId 字段 —— 改谁的资料只能由 token 决定
 */
@Data
public class UpdateProfileRequest {

    @Size(max = 20, message = "昵称最多 20 个字")
    private String nickname;

    @Size(max = 255, message = "头像地址过长")
    private String avatar;
}