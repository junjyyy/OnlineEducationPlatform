package com.onlineedu.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 注册趋势的一天：某一天新增注册的人数
 */
@Data
public class RegisterTrendVO {

    /** 日期，例如 2026-12-16（JSON 里是字符串 "2026-12-16"） */
    private LocalDate date;

    /** 当天新注册的用户数，没有就是 0 */
    private Long registerCount;
}