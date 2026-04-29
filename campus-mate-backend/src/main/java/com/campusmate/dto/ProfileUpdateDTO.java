package com.campusmate.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProfileUpdateDTO {

    @NotBlank(message = "不能为空")
    private String nickname;
    private String avatarUrl;
    private String school;
    private String college;
    private String grade;
    private Integer gender;
    private String bio;
    private String tags;
}
