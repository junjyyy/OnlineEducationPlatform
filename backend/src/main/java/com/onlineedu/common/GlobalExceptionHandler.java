package com.onlineedu.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

/**
 * 全局异常处理器 —— 整个项目里任何地方抛出的异常，都会被这里"接住"
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** ① 专门处理我们自己的业务异常：把真实原因告诉用户 */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常：{}", e.getMessage());
        return Result.error(e.getMessage());
    }

    /** 处理参数校验失败（手机号格式不对、密码太短等） */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidException(MethodArgumentNotValidException e) {
        // 取出第一条校验失败的提示语
        String message = "参数不正确";
        if (!e.getBindingResult().getFieldErrors().isEmpty()) {
            message = e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        }
        log.warn("参数校验失败：{}", message);
        return Result.error(message);
    }

    /** 文件超过框架上限（max-file-size）——不处理的话会走到兜底，返回"服务器繁忙"，看不出是文件太大 */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        log.warn("上传文件超出框架限制：{}", e.getMessage());
        return Result.error("文件太大，单个文件不能超过 200MB");
    }

    /** 表单里没有 file 字段（前端字段名写错了） */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public Result<Void> handleMissingPart(MissingServletRequestPartException e) {
        log.warn("缺少上传部件：{}", e.getRequestPartName());
        return Result.error("请选择要上传的文件（表单字段名要写成 file）");
    }

    /** ② 兜底：处理其它所有没预料到的异常 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常：", e);          // 完整报错堆栈打到控制台，方便我们排查
        return Result.error("服务器繁忙，请稍后再试");   // 给用户的只说这一句
    }
}