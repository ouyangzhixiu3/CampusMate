package com.campusmate.controller;

import com.campusmate.auth.AuthService;
import com.campusmate.auth.LoginUserHolder;
import com.campusmate.common.Result;
import com.campusmate.dto.ProfileUpdateDTO;
import com.campusmate.dto.LoginDTO;
import com.campusmate.dto.UserUpdateDTO;
import com.campusmate.service.UserService;
import com.campusmate.vo.JoinVO;
import com.campusmate.vo.NotificationVO;
import com.campusmate.vo.PostVO;
import com.campusmate.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/mock-login")
    public Result<UserVO> mockLogin(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.mockLogin(dto));
    }

    @GetMapping("/{id}")
    public Result<UserVO> getUser(@PathVariable Long id) {
        return Result.success(userService.getUserInfo(id));
    }

    @PutMapping("/{id}")
    public Result<UserVO> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
        requireSelf(id);
        return Result.success(userService.updateUserInfo(id, dto));
    }

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@Valid @RequestBody ProfileUpdateDTO dto) {
        return Result.success(authService.updateProfile(dto));
    }

    @GetMapping("/{userId}/posts")
    public Result<List<PostVO>> getMyPosts(@PathVariable Long userId) {
        requireSelf(userId);
        return Result.success(userService.getMyPosts(userId));
    }

    @GetMapping("/{userId}/joins")
    public Result<List<PostVO>> getMyJoins(@PathVariable Long userId) {
        requireSelf(userId);
        return Result.success(userService.getMyJoins(userId));
    }

    @GetMapping("/{userId}/applications")
    public Result<List<JoinVO>> getMyApplications(@PathVariable Long userId) {
        requireSelf(userId);
        return Result.success(userService.getMyApplications(userId));
    }

    @GetMapping("/{userId}/notifications")
    public Result<List<NotificationVO>> getNotifications(@PathVariable Long userId) {
        requireSelf(userId);
        return Result.success(userService.getNotifications(userId));
    }

    @PutMapping("/{userId}/notifications/read-all")
    public Result<Void> readAllNotifications(@PathVariable Long userId) {
        requireSelf(userId);
        userService.readAllNotifications(userId);
        return Result.success();
    }

    private void requireSelf(Long userId) {
        if (!userId.equals(LoginUserHolder.getUserId())) {
            throw new IllegalArgumentException("只能操作当前登录用户的数据");
        }
    }
}
