package com.example.order.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * 全局异常处理器
 *
 * 处理:
 * 1. 参数错误 (IllegalArgumentException)
 * 2. 业务异常 (RuntimeException)
 * 3. 参数校验失败 (MethodArgumentNotValidException)
 * 4. 缺少请求参数 (MissingServletRequestParameterException)
 * 5. 请求体解析失败 (HttpMessageNotReadableException)
 * 6. 请求方法不支持 (HttpRequestMethodNotSupportedException)
 * 7. 接口不存在 (NoHandlerFoundException)
 * 8. 其他未知异常 (Exception)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 1. 参数错误 (IllegalArgumentException)
     * 业务层抛出的参数校验异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleIllegalArgument(IllegalArgumentException e) {
        return Result.badRequest("参数错误: " + e.getMessage());
    }

    /**
     * 2. 业务异常 (RuntimeException)
     * 如: 商品不存在、订单状态不允许操作等
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public Result<Void> handleRuntime(RuntimeException e) {
        return Result.businessError("业务异常: " + e.getMessage());
    }

    /**
     * 3. 参数校验失败 (MethodArgumentNotValidException)
     * @RequestBody 校验失败时触发
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数校验失败");
        return Result.badRequest(message);
    }

    /**
     * 4. 缺少请求参数
     * @RequestParam 参数缺失时触发
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMissingParam(MissingServletRequestParameterException e) {
        return Result.badRequest("缺少请求参数: " + e.getParameterName());
    }

    /**
     * 5. 请求体解析失败
     * JSON 格式错误时触发
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        return Result.badRequest("请求体解析失败，请检查 JSON 格式");
    }

    /**
     * 6. 请求方法不支持
     * 如: 用 GET 访问 POST 接口
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<Void> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return Result.error(405, "不支持的请求方法: " + e.getMethod());
    }

    /**
     * 7. 接口不存在 (404)
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> handleNotFound(NoHandlerFoundException e) {
        return Result.notFound("接口不存在: " + e.getRequestURL());
    }

    /**
     * 8. 其他未知异常 (兜底处理)
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        return Result.error("服务器内部错误: " + e.getMessage());
    }
}
