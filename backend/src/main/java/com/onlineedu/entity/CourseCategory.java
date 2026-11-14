package com.onlineedu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程分类实体类
 * <p>
 * 这个类就是数据库表 course_category 在 Java 里的"影子"：
 * 表里有几个字段，这个类就有几个属性；表里一行数据，就是这里的一个对象。
 */
@Data                       // Lombok 注解：自动生成 get/set/toString 等方法
@TableName("course_category")   // 告诉 MyBatis-Plus：这个类对应哪张表
public class CourseCategory {

    /** 分类编号（对应表里的 id，主键，数据库自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类名称 */
    private String name;

    /** 排序号 */
    private Integer sort;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 修改时间 */
    private LocalDateTime updateTime;
}
