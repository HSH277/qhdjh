package com.example.order.common;

import lombok.Data;

/**
 * 统一返回结果类
 *
 * 包含: 状态码(code)、消息(message)、数据(data)、分页信息(pageResult)
 */
@Data
public class Result<T> {

    /** 状态码: 200成功, 400参数错误, 404不存在, 500服务器错误 */
    private int code;

    /** 响应消息 */
    private String message;

    /** 响应数据 */
    private T data;

    /** 分页信息 (仅分页查询时返回) */
    private PageResult pageResult;

    // ==================== 成功响应 ====================

    /** 成功 (无数据) */
    public static <T> Result<T> success() {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("操作成功");
        return r;
    }

    /** 成功 (带数据) */
    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("操作成功");
        r.setData(data);
        return r;
    }

    /** 成功 (自定义消息 + 数据) */
    public static <T> Result<T> success(String message, T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage(message);
        r.setData(data);
        return r;
    }

    /** 成功 (带分页信息) */
    public static <T> Result<T> success(T data, PageResult pageResult) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("查询成功");
        r.setData(data);
        r.setPageResult(pageResult);
        return r;
    }

    // ==================== 错误响应 ====================

    /** 参数错误 (400) */
    public static <T> Result<T> badRequest(String message) {
        Result<T> r = new Result<>();
        r.setCode(400);
        r.setMessage(message);
        return r;
    }

    /** 未找到 (404) */
    public static <T> Result<T> notFound(String message) {
        Result<T> r = new Result<>();
        r.setCode(404);
        r.setMessage(message);
        return r;
    }

    /** 业务异常 (422) */
    public static <T> Result<T> businessError(String message) {
        Result<T> r = new Result<>();
        r.setCode(422);
        r.setMessage(message);
        return r;
    }

    /** 服务器错误 (500) */
    public static <T> Result<T> error(String message) {
        Result<T> r = new Result<>();
        r.setCode(500);
        r.setMessage(message);
        return r;
    }

    /** 自定义错误码 */
    public static <T> Result<T> error(int code, String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }
}
