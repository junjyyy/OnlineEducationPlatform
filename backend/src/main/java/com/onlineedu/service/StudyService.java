package com.onlineedu.service;

import com.onlineedu.dto.MyCourseVO;
import com.onlineedu.dto.ReportProgressRequest;
import com.onlineedu.dto.VideoProgressVO;
import com.onlineedu.entity.CourseMaterial;
import com.onlineedu.entity.CourseVideo;

import java.util.List;

public interface StudyService {

    /** 我的课程列表（只含已支付的订单） */
    List<MyCourseVO> myCourses(Long userId);

    List<CourseVideo> listVideos(Long userId, Long courseId);

    List<CourseMaterial> listMaterials(Long userId, Long courseId);

    /** 查询整门课的学习进度（包含没学过的课时，progress=0） */
    List<VideoProgressVO> courseProgress(Long userId, Long courseId);

    /** 上报某个课时的学习进度 */
    void reportProgress(Long userId, Long courseId, ReportProgressRequest request);

    /** 下载课件：校验买过 → 下载次数 +1 → 返回文件地址 */
    String downloadMaterial(Long userId, Long materialId);
}