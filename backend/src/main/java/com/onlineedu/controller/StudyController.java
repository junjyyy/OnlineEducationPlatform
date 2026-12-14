package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.dto.MyCourseVO;
import com.onlineedu.dto.ReportProgressRequest;
import com.onlineedu.dto.VideoProgressVO;
import com.onlineedu.entity.CourseMaterial;
import com.onlineedu.entity.CourseVideo;
import com.onlineedu.service.StudyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

    /** 课程课时列表（必须买过） */
    @GetMapping("/course/{courseId}/videos")
    public Result<List<CourseVideo>> videos(@PathVariable Long courseId) {
        return Result.success(studyService.listVideos(UserContext.getUserId(), courseId));
    }

    /** 课程资料列表（必须买过） */
    @GetMapping("/course/{courseId}/materials")
    public Result<List<CourseMaterial>> materials(@PathVariable Long courseId) {
        return Result.success(studyService.listMaterials(UserContext.getUserId(), courseId));
    }

    /** 查询整门课的学习进度（含每个课时的断点位置） */
    @GetMapping("/course/{courseId}/progress")
    public Result<List<VideoProgressVO>> progress(@PathVariable Long courseId) {
        return Result.success(studyService.courseProgress(UserContext.getUserId(), courseId));
    }

    /** 上报某个课时的学习进度 */
    @PostMapping("/course/{courseId}/progress")
    public Result<Void> reportProgress(@PathVariable Long courseId,
                                       @RequestBody @Valid ReportProgressRequest request) {
        studyService.reportProgress(UserContext.getUserId(), courseId, request);
        return Result.success();
    }

    /** 下载课件（会累加下载次数） */
    @GetMapping("/material/{id}/download")
    public Result<String> download(@PathVariable Long id) {
        return Result.success(studyService.downloadMaterial(UserContext.getUserId(), id));
    }
}