package com.campusmate.auth;

import com.campusmate.dto.ProfileUpdateDTO;
import com.campusmate.dto.WxLoginDTO;
import com.campusmate.vo.LoginVO;
import com.campusmate.vo.UserVO;

public interface AuthService {

    LoginVO wxLogin(WxLoginDTO dto);

    UserVO me();

    void logout();

    UserVO updateProfile(ProfileUpdateDTO dto);
}
