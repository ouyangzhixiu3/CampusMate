package com.campusmate.vo;

import lombok.Data;

@Data
public class MemberVO {

    private Long userId;
    private String nickname;
    private String avatarUrl;
    private String school;
    private String role;
}
