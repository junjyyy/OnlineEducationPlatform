package com.onlineedu.common;

import lombok.Data;

/**
 * 统一返回结果类
 * 所有接口都返回这个格式，前端处理逻辑就统一了
 */

@Data
public class Result<T> {
    /** 状态码：200 成功，其他失败*/
    private Integer code;

    /** 提示信息 */
    private String message;

    /** 具体数据。T 是"待定类型"，用的时候再决定装什么 */
    private T data;

    /** 成功：带数据（比如查询结果） */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /** 成功：不带数据（比如删除成功） */
    public static <T> Result<T> success() {
        return success(null);
    }

    /** 失败：带错误提示 */
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    /** 失败：自定义状态码（比如 401 未登录、403 无权限） */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
