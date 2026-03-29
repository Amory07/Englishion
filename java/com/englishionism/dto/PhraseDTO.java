package com.englishionism.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 词组数据传输对象
 */
@Data
public class PhraseDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String phrase;
    private String translation;
    private String category;
    private String example;
    private Long userId;
    private String status;
    private Date createTime;
    private Date updateTime;
}