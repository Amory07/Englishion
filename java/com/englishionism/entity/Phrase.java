package com.englishionism.entity;

import lombok.Data;
import java.util.Date;

/**
 * 词组实体类
 */
@Data
public class Phrase {
    private Long id;            // 词组ID
    private String phrase;      // 词组
    private String meaning;     // 释义
    private String example;     // 例句
    private String category;    // 分类
    private String source;      // 来源
    private Integer userId;     // 用户ID（如果是用户添加）
    private String status;      // 状态：PENDING, APPROVED
    private Date createTime;    // 创建时间

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhrase() {
        return phrase;
    }

    public void setPhrase(String phrase) {
        this.phrase = phrase;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }

    public String getExample() {
        return example;
    }

    public void setExample(String example) {
        this.example = example;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}