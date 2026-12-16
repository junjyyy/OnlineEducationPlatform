package com.onlineedu.dto;

import lombok.Data;

/**
 * 课程分类分布：饼图的一个扇区
 */
@Data
public class CategoryStatVO {

    /** 分类名称 */
    private String categoryName;

    /** 该分类下的课程数（含待审核、已下架） */
    private Long courseCount;
}