package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.dto.UpdateProfileRequest;
import com.onlineedu.dto.UserProfileVO;
import com.onlineedu.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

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
}