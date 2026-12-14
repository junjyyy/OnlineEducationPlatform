package com.onlineedu.controller;

import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.dto.*;
import com.onlineedu.entity.*;
import com.onlineedu.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;
    private final CourseService courseService;
    private final TeacherVideoService teacherVideoService;
    private final TeacherMaterialService teacherMaterialService;
    private final TeacherStudentService teacherStudentService;

    /**
     * 提交教师身份申请
     * 只要求登录，不限制角色（学生也能用）
     */
    @PostMapping("/apply")
    public Result<Void> apply(@RequestBody @Valid TeacherApplyRequest request) {
        teacherService.apply(UserContext.getUserId(), request);
        return Result.success();
    }

    /**
     * 查询我的教师申请状态
     */
    @GetMapping("/my-apply")
    public Result<TeacherApply> myApply() {
        return Result.success(teacherService.myApply(UserContext.getUserId()));
    }

    @RequireRole("TEACHER")
    @GetMapping("/my-courses")
    public Result<PageResult<Course>> myCourses(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status) {

        long safeCurrent = Math.max(current, 1);
        long safeSize = Math.min(Math.max(size, 1), 50);

        Long teacherId = UserContext.getUserId();   // ★ 从登录态拿，不从前端拿
        return Result.success(
                courseService.pageMyCourses(safeCurrent, safeSize, teacherId, status));
    }

    @RequireRole("TEACHER")
    @PostMapping("/course")
    public Result<Course> createCourse(@RequestBody @Valid CourseCreateRequest request) {
        return Result.success(courseService.createCourse(UserContext.getUserId(), request));
    }

    @RequireRole("TEACHER")
    @PutMapping("/course/{id}")
    public Result<Course> updateCourse(@PathVariable Long id,
                                       @RequestBody @Valid CourseUpdateRequest request) {
        return Result.success(
                courseService.updateCourse(UserContext.getUserId(), id, request));
    }

    @RequireRole("TEACHER")
    @PutMapping("/course/{id}/off-shelf")
    public Result<Course> offShelfCourse(@PathVariable Long id) {
        return Result.success(
                courseService.offShelfCourse(UserContext.getUserId(), id));
    }

    @RequireRole("TEACHER")
    @DeleteMapping("/course/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(UserContext.getUserId(), id);
        return Result.success();
    }

    @RequireRole("TEACHER")
    @GetMapping("/course/{courseId}/videos")
    public Result<List<CourseVideo>> listVideos(@PathVariable Long courseId) {
        return Result.success(
                teacherVideoService.listVideos(UserContext.getUserId(), courseId));
    }

    @RequireRole("TEACHER")
    @PostMapping("/course/{courseId}/videos")
    public Result<CourseVideo> addVideo(@PathVariable Long courseId,
                                        @RequestBody @Valid CourseVideoRequest request) {
        return Result.success(
                teacherVideoService.addVideo(UserContext.getUserId(), courseId, request));
    }

    @RequireRole("TEACHER")
    @PutMapping("/videos/{id}")
    public Result<CourseVideo> updateVideo(@PathVariable Long id,
                                           @RequestBody @Valid CourseVideoRequest request) {
        return Result.success(
                teacherVideoService.updateVideo(UserContext.getUserId(), id, request));
    }

    @RequireRole("TEACHER")
    @DeleteMapping("/videos/{id}")
    public Result<Void> deleteVideo(@PathVariable Long id) {
        teacherVideoService.deleteVideo(UserContext.getUserId(), id);
        return Result.success();
    }

    @RequireRole("TEACHER")
    @PostMapping(value = "/course/{courseId}/video-file",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> uploadVideoFile(@PathVariable Long courseId,
                                          @RequestParam("file") MultipartFile file) {
        return Result.success(
                teacherVideoService.uploadVideo(UserContext.getUserId(), courseId, file));
    }

    @RequireRole("TEACHER")
    @GetMapping("/course/{courseId}/materials")
    public Result<List<CourseMaterial>> listMaterials(@PathVariable Long courseId) {
        return Result.success(
                teacherMaterialService.listMaterials(UserContext.getUserId(), courseId));
    }

    /** 上传课件：文件和名字一起提交，一次落库 */
    @RequireRole("TEACHER")
    @PostMapping(value = "/course/{courseId}/materials",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<CourseMaterial> uploadMaterial(
            @PathVariable Long courseId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "name", required = false) String name) {
        return Result.success(teacherMaterialService.uploadMaterial(
                UserContext.getUserId(), courseId, file, name));
    }

    @RequireRole("TEACHER")
    @DeleteMapping("/materials/{id}")
    public Result<Void> deleteMaterial(@PathVariable Long id) {
        teacherMaterialService.deleteMaterial(UserContext.getUserId(), id);
        return Result.success();
    }

    /** 班级学生名单：谁买了这门课、学到哪了、考了多少分 */
    @RequireRole("TEACHER")
    @GetMapping("/course/{courseId}/students")
    public Result<List<ClassStudentVO>> listStudents(@PathVariable Long courseId) {
        return Result.success(
                teacherStudentService.listClassStudents(UserContext.getUserId(), courseId));
    }

    /** 录入/修改某个学生的成绩（同一学生重复提交会覆盖，不会新增第二条） */
    @RequireRole("TEACHER")
    @PutMapping("/course/{courseId}/students/{studentId}/grade")
    public Result<CourseGrade> gradeStudent(@PathVariable Long courseId,
                                            @PathVariable Long studentId,
                                            @RequestBody @Valid GradeRequest request) {
        return Result.success(teacherStudentService.gradeStudent(
                UserContext.getUserId(), courseId, studentId, request));
    }
}