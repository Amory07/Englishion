package com.englishionism.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 文章数据传输对象
 */
@Data
public class ArticleDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String content;
    private String category;
    private String tags;
    private Long userId;
    private Integer viewCount;
    private Integer likeCount;
    private String status;
    private Date createTime;
    private Date updateTime;
}