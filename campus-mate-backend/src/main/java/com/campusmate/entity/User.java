package com.campusmate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String openid;
    private String nickname;
    private String avatarUrl;
    private String school;
    private String college;
    private String grade;
    private Integer gender;
    private String bio;
    private String tags;
    private Integer creditScore;
    private String unionid;
    private String sessionKey;
    private String phone;
    private String loginType;
    private Integer profileCompleted;
    private LocalDateTime lastLoginTime;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
