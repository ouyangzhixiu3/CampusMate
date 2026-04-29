package com.campusmate.vo;

import lombok.Data;

@Data
public class UserVO {

    private Long id;
    private String nickname;
    private String avatarUrl;
    private String school;
    private String college;
    private String grade;
    private Integer gender;
    private String bio;
    private String tags;
    private Integer creditScore;
    private String phone;
    private String loginType;
    private Integer profileCompleted;
    private Integer status;
}
