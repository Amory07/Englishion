package com.englishionism.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 语句数据传输对象
 */
@Data
public class SentenceDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String sentence;
    private String translation;
    private String category;
    private String scenario;
    private Long userId;
    private String status;
    private Date createTime;
    private Date updateTime;
}