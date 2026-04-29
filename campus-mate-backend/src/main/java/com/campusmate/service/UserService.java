package com.campusmate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusmate.dto.LoginDTO;
import com.campusmate.dto.UserUpdateDTO;
import com.campusmate.entity.User;
import com.campusmate.vo.JoinVO;
import com.campusmate.vo.NotificationVO;
import com.campusmate.vo.PostVO;
import com.campusmate.vo.UserVO;

import java.util.List;

public interface UserService extends IService<User> {

    UserVO mockLogin(LoginDTO dto);

    UserVO getUserInfo(Long id);

    UserVO updateUserInfo(Long id, UserUpdateDTO dto);

    List<PostVO> getMyPosts(Long userId);

    List<PostVO> getMyJoins(Long userId);

    List<JoinVO> getMyApplications(Long userId);

    List<NotificationVO> getNotifications(Long userId);

    void readAllNotifications(Long userId);
}
