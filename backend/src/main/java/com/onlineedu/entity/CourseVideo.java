package com.onlineedu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程课时（一节视频）
 */
@Data
@TableName("course_video")
public class CourseVideo {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属课程 */
    private Long courseId;

    /** 课时名称，如「第1章 环境搭建」 */
    private String title;

    /** 视频文件地址，如 /videos/java/c01.mp4 */
    private String videoUrl;

    /** 时长（秒） */
    private Integer duration;

    /** 排序号，越小越靠前 */
    private Integer sort;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}