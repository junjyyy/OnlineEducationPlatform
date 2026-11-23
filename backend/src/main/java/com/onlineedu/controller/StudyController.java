package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.dto.MyCourseVO;
import com.onlineedu.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    /** 我的课程（必须登录） */
    @GetMapping("/my-courses")
    public Result<List<MyCourseVO>> myCourses() {
        Long userId = UserContext.getUserId();
        return Result.success(studyService.myCourses(userId));
    }
}