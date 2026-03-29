package com.englishionism.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户数据传输对象
 */
@Data
public class UserDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String nickname;
    private String avatar;
    private String role; // USER, ADMIN
    private String status; // ACTIVE, INACTIVE
    private Integer points;
    private Date createTime;
    private Date updateTime;
}