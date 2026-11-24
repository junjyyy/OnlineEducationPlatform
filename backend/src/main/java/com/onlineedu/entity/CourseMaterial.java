package com.onlineedu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程课件资料（PDF / ZIP 等）
 */
@Data
@TableName("course_material")
public class CourseMaterial {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属课程 */
    private Long courseId;

    /** 资料名称 */
    private String name;

    /** 文件地址 */
    private String fileUrl;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 下载次数 */
    private Integer downloadCount;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}