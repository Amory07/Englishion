package com.englishionism.dto.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页查询请求参数
 */
@Data
public class PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer page = 1;         // 页码，默认第一页
    private Integer pageSize = 10;    // 每页条数，默认10条
    private String keyword;           // 搜索关键词
    private String category;          // 分类
    private String sortBy;            // 排序字段
    private String sortOrder;         // 排序方向：asc或desc
}