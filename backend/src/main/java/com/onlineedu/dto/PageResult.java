package com.onlineedu.dto;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

/**
 * 分页返回结果（自己定义的，不直接把 IPage 扔给前端）
 */
@Data
public class PageResult<T> {

    /** 当前页的数据 */
    private List<T> records;

    /** 总记录数，前端用它算总共几页 */
    private long total;

    /** 当前页码，从 1 开始 */
    private long current;

    /** 每页条数 */
    private long size;

    /** 总页数，= ceil(total / size) */
    private long pages;

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();    // ① 造一个空的结果对象
        result.setRecords(page.getRecords());         // ② 当前页的数据
        result.setTotal(page.getTotal());             // ③ 总记录数
        result.setCurrent(page.getCurrent());         // ④ 当前页码
        result.setSize(page.getSize());               // ⑤ 每页条数
        result.setPages(page.getPages());             // ⑥ 总页数
        return result;                                // ⑦ 返回搬好的结果
    }
}