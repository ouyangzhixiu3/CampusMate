package com.campusmate.controller;

import com.campusmate.auth.LoginUserHolder;
import com.campusmate.common.Result;
import com.campusmate.service.UserService;
import com.campusmate.vo.JoinVO;
import com.campusmate.vo.NotificationVO;
import com.campusmate.vo.PostVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private final UserService userService;

    public MeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/posts")
    public Result<List<PostVO>> posts() {
        return Result.success(userService.getMyPosts(LoginUserHolder.getUserId()));
    }

    @GetMapping("/joins")
    public Result<List<PostVO>> joins() {
        return Result.success(userService.getMyJoins(LoginUserHolder.getUserId()));
    }

    @GetMapping("/applications")
    public Result<List<JoinVO>> applications() {
        return Result.success(userService.getMyApplications(LoginUserHolder.getUserId()));
    }

    @GetMapping("/notifications")
    public Result<List<NotificationVO>> notifications() {
        return Result.success(userService.getNotifications(LoginUserHolder.getUserId()));
    }

    @PutMapping("/notifications/read-all")
    public Result<Void> readAllNotifications() {
        userService.readAllNotifications(LoginUserHolder.getUserId());
        return Result.success();
    }
}
