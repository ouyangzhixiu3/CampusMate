package com.campusmate.vo;

import lombok.Data;

import java.util.List;

@Data
public class PostMemberVO {

    private MemberVO publisher;
    private List<MemberVO> members;
}
