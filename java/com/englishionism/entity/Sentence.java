package com.englishionism.entity;

import lombok.Data;
import java.util.Date;

/**
 * 语句实体类
 */
@Data
public class Sentence {
    private Long id;            // 语句ID
    private String sentence;    // 语句内容
    private String translation; // 翻译
    private String author;      // 作者
    private String source;      // 来源
    private String category;    // 分类
    private Integer userId;     // 用户ID（如果是用户添加）
    private String status;      // 状态：PENDING, APPROVED
    private Date createTime;    // 创建时间

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSentence() {
        return sentence;
    }

    public void setSentence(String sentence) {
        this.sentence = sentence;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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