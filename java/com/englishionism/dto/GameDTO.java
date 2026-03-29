package com.englishionism.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 游戏数据传输对象
 */
@Data
public class GameDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String description;
    private String type;
    private String level;
    private Integer duration;
    private String rules;
    private String status;
    private Date createTime;
    private Date updateTime;
}