package com.onlineedu.service;

import com.onlineedu.dto.MyCourseVO;

import java.util.List;

public interface StudyService {

    /** 我的课程列表（只含已支付的订单） */
    List<MyCourseVO> myCourses(Long userId);
}