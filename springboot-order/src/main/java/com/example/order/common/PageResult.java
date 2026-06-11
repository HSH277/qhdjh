package com.example.order.common;

import lombok.Data;

/**
 * 分页信息类
 *
 * 封装分页查询的元数据
 */
@Data
public class PageResult {

    /** 当前页码 */
    private int page;

    /** 每页条数 */
    private int pageSize;

    /** 总记录数 */
    private long total;

    /** 总页数 */
    private int totalPages;

    public PageResult() {}

    public PageResult(int page, int pageSize, long total) {
        this.page = page;
        this.pageSize = pageSize;
        this.total = total;
        this.totalPages = (int) Math.ceil((double) total / pageSize);
    }

    /** 静态工厂方法 */
    public static PageResult of(int page, int pageSize, long total) {
        return new PageResult(page, pageSize, total);
    }
}
