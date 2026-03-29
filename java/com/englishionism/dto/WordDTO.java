package com.englishionism.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 单词数据传输对象
 */
@Data
public class WordDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String word;
    private String phonetic;
    private String translation;
    private String partOfSpeech;
    private String category;
    private String difficulty;
    private String example;
    private Long userId;
    private Integer errorCount;
    private Integer learnCount;
    private Integer correctCount;
    private String status;
    private Date createTime;
    private Date updateTime;
}