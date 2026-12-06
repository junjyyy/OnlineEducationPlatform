package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.dto.ChangePasswordRequest;
import com.onlineedu.dto.UpdateProfileRequest;
import com.onlineedu.dto.UserProfileVO;
import com.onlineedu.service.ProfileService;
import com.onlineedu.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final TokenService tokenService;

    /** 查我的资料 */
    @GetMapping("/info")
    public Result<UserProfileVO> info() {
        return Result.success(profileService.getProfile(UserContext.getUserId()));
    }

    /** 改我的资料（昵称、头像） */
    @PutMapping("/info")
    public Result<Void> update(@RequestBody @Valid UpdateProfileRequest request) {
        profileService.updateProfile(UserContext.getUserId(), request);
        return Result.success();
    }

    /** 上传头像（multipart/form-data，字段名 avatar） */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("avatar") MultipartFile file) {
        return Result.success(profileService.uploadAvatar(UserContext.getUserId(), file));
    }

    /**
     * 修改密码
     * 成功后当场把当前 token 作废，强制重新登录
     */
    @PutMapping("/password")
    public Result<Void> changePassword(
            @RequestBody @Valid ChangePasswordRequest request,
            @RequestHeader(value = "Authorization", required = false) String header) {

        profileService.changePassword(UserContext.getUserId(), request);

        // 密码变了，这个 token 就不该再有资格用
        if (header != null && header.startsWith("Bearer ")) {
            tokenService.logout(header.substring(7));
        }
        return Result.success();
    }
}