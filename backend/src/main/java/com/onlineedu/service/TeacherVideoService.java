package com.onlineedu.service;

import com.onlineedu.dto.CourseVideoRequest;
import com.onlineedu.entity.CourseVideo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface TeacherVideoService {

    /** 查某门课的全部课时（老师管理视角，不限制课程状态） */
    List<CourseVideo> listVideos(Long teacherId, Long courseId);

    /** 给某门课新增一节 */
    CourseVideo addVideo(Long teacherId, Long courseId, CourseVideoRequest request);

    /** 改一节（只能改自己课的） */
    CourseVideo updateVideo(Long teacherId, Long videoId, CourseVideoRequest request);

    /** 删一节（只能删自己课的），连带删掉学生的学习记录 */
    void deleteVideo(Long teacherId, Long videoId);

    /** 上传课时视频文件，返回可播放的 URL（只落磁盘，不落库；落库在 addVideo） */
    String uploadVideo(Long teacherId, Long courseId, MultipartFile file);
}