package com.campusmate.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JoinVO {

    private Long id;
    private Long postId;
    private Long userId;
    private String applicantName;
    private String applicantAvatarUrl;
    private String message;
    private Integer status;
    private String statusText;
    private PostVO post;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
