package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.config.FileConfig;
import com.onlineedu.dto.CourseVideoRequest;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.CourseVideo;
import com.onlineedu.entity.StudyRecord;
import com.onlineedu.mapper.CourseMapper;
import com.onlineedu.mapper.CourseVideoMapper;
import com.onlineedu.mapper.StudyRecordMapper;
import com.onlineedu.service.TeacherVideoService;
import com.onlineedu.util.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherVideoServiceImpl implements TeacherVideoService {

    private final CourseMapper courseMapper;
    private final CourseVideoMapper courseVideoMapper;
    private final StudyRecordMapper studyRecordMapper;
    private final FileConfig fileConfig;

    @Override
    public List<CourseVideo> listVideos(Long teacherId, Long courseId) {
        requireOwnedCourse(teacherId, courseId);
        return courseVideoMapper.selectList(
                new LambdaQueryWrapper<CourseVideo>()
                        .eq(CourseVideo::getCourseId, courseId)
                        .orderByAsc(CourseVideo::getSort)
                        .orderByAsc(CourseVideo::getId));
    }

    @Override
    @Transactional
    public CourseVideo addVideo(Long teacherId, Long courseId, CourseVideoRequest request) {
        // ① 归属校验：这门课必须是我的
        Course course = requireOwnedCourse(teacherId, courseId);

        // ② 组装
        CourseVideo video = new CourseVideo();
        video.setCourseId(courseId);                       // ★ 从 URL 来，不是从 body 来
        video.setTitle(request.getTitle().trim());
        video.setVideoUrl(request.getVideoUrl().trim());
        video.setDuration(request.getDuration());
        video.setSort(request.getSort() != null ? request.getSort() : nextSort(courseId));

        LocalDateTime now = LocalDateTime.now();
        video.setCreateTime(now);
        video.setUpdateTime(now);

        courseVideoMapper.insert(video);

        // ③ 已上架的课动了内容 → 退回待审核（和改课程信息同一套规则）
        pushBackToAuditIfPublished(course);

        return video;
    }

    @Override
    @Transactional
    public CourseVideo updateVideo(Long teacherId, Long videoId, CourseVideoRequest request) {
        // ① 归属校验 + 顺便拿到这门课（校验失败会直接抛异常，不会往下走）
        Course course = requireOwnedVideo(teacherId, videoId);

        // ② 只放允许改的字段（和改课程一样的"残缺对象"写法）
        CourseVideo patch = new CourseVideo();
        patch.setId(videoId);
        patch.setTitle(request.getTitle().trim());
        patch.setVideoUrl(request.getVideoUrl().trim());
        patch.setDuration(request.getDuration());
        if (request.getSort() != null) {        // 没传就不动排序
            patch.setSort(request.getSort());
        }
        patch.setUpdateTime(LocalDateTime.now());

        courseVideoMapper.updateById(patch);

        // ③ 已上架的课动了内容 → 退回待审核
        pushBackToAuditIfPublished(course);

        return courseVideoMapper.selectById(videoId);
    }

    @Override
    @Transactional
    public void deleteVideo(Long teacherId, Long videoId) {
        // ① 归属校验
        requireOwnedVideo(teacherId, videoId);

        // ② 先删学生的学习记录（否则留下指向不存在课时的孤儿记录）
        studyRecordMapper.delete(
                new LambdaQueryWrapper<StudyRecord>()
                        .eq(StudyRecord::getVideoId, videoId));

        // ③ 再删课时本身
        courseVideoMapper.deleteById(videoId);
    }

    @Override
    public String uploadVideo(Long teacherId, Long courseId, MultipartFile file) {
        // ① 归属校验：只能往自己的课里传文件
        requireOwnedCourse(teacherId, courseId);

        // ② 存盘，返回 /uploads/video/xxxx.mp4
        // ★ 这里没有 @Transactional：只写磁盘、不写数据库，不需要事务
        return FileUtil.saveVideo(file, "video",
                fileConfig.getUploadDir(), fileConfig.getAccessPrefix());
    }

    /** 查最大 sort 再 +1；没课时就从 1 开始 */
    private int nextSort(Long courseId) {
        CourseVideo last = courseVideoMapper.selectOne(
                new LambdaQueryWrapper<CourseVideo>()
                        .eq(CourseVideo::getCourseId, courseId)
                        .orderByDesc(CourseVideo::getSort)
                        .orderByDesc(CourseVideo::getId)
                        .last("LIMIT 1"));
        return (last == null || last.getSort() == null) ? 1 : last.getSort() + 1;
    }

    /** 课程必须存在且属于这个老师，否则抛异常 */
    private Course requireOwnedCourse(Long teacherId, Long courseId) {
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("课程不存在");
        }
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        if (!course.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作该课程");
        }
        return course;
    }

    /** 课时必须存在，且它所属的课程属于这个老师 */
    private Course requireOwnedVideo(Long teacherId, Long videoId) {
        if (videoId == null || videoId <= 0) {
            throw new BusinessException("课时不存在");
        }
        CourseVideo video = courseVideoMapper.selectById(videoId);
        if (video == null) {
            throw new BusinessException("课时不存在");
        }
        Course course = courseMapper.selectById(video.getCourseId());
        if (course == null || !course.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作该课时");
        }
        return course;
    }

    /** 已上架（status=1）的课，内容一改就退回待审核（status=0） */
    private void pushBackToAuditIfPublished(Course course) {
        if (course != null && course.getStatus() != null && course.getStatus() == 1) {
            Course patch = new Course();
            patch.setId(course.getId());
            patch.setStatus(0);
            patch.setUpdateTime(LocalDateTime.now());
            courseMapper.updateById(patch);
        }
    }
}