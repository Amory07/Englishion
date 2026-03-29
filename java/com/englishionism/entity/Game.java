package com.englishionism.entity;

import lombok.Data;

/**
 * 游戏关卡实体类
 */
@Data
public class Game {
    private Long id;            // 游戏ID
    private String name;        // 游戏名称
    private String description; // 游戏描述
    private Integer level;      // 关卡级别
    private String type;        // 游戏类型：拼写、找单词等
    private String content;     // 游戏内容配置
    private Integer wordCount;  // 包含单词数量
    private Integer passScore;  // 通过分数
    private Integer duration;   // 游戏时长（秒）
    private String status;      // 状态：ACTIVE, INACTIVE

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getWordCount() {
        return wordCount;
    }

    public void setWordCount(Integer wordCount) {
        this.wordCount = wordCount;
    }

    public Integer getPassScore() {
        return passScore;
    }

    public void setPassScore(Integer passScore) {
        this.passScore = passScore;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}