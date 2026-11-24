package com.onlineedu.service;

import com.onlineedu.dto.MyCourseVO;
import com.onlineedu.entity.CourseMaterial;
import com.onlineedu.entity.CourseVideo;

import java.util.List;

public interface StudyService {

    /** 我的课程列表（只含已支付的订单） */
    List<MyCourseVO> myCourses(Long userId);

    List<CourseVideo> listVideos(Long userId, Long courseId);

    List<CourseMaterial> listMaterials(Long userId, Long courseId);
}