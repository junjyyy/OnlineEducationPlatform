package com.onlineedu.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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

    /** ② 兜底：处理其它所有没预料到的异常 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常：", e);          // 完整报错堆栈打到控制台，方便我们排查
        return Result.error("服务器繁忙，请稍后再试");   // 给用户的只说这一句
    }
}