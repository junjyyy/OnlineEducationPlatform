package com.onlineedu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("course")
public class Course {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long teacherId;

    private Long categoryId;

    private String title;

    private String cover;

    /** 价格用 BigDecimal，不能用 double */
    private BigDecimal price;

    private String description;

    /** 0待审核 1已上架 2已下架 */
    private Integer status;

    /** 0普通 1热门 */
    private Integer isHot;

    /** 审核备注（驳回原因）；重新提交或审核通过后为 null */
    private String auditRemark;

    /** 最近一次审核时间 */
    private LocalDateTime auditTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}