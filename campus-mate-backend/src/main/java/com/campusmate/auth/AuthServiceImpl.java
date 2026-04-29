package com.campusmate.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.campusmate.dto.ProfileUpdateDTO;
import com.campusmate.dto.WxLoginDTO;
import com.campusmate.entity.User;
import com.campusmate.entity.UserToken;
import com.campusmate.mapper.UserMapper;
import com.campusmate.mapper.UserTokenMapper;
import com.campusmate.vo.LoginVO;
import com.campusmate.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final UserTokenMapper userTokenMapper;

    @Value("${campusmate.auth.mode:mock}")
    private String authMode;

    @Value("${campusmate.auth.token-expire-days:7}")
    private long tokenExpireDays;

    public AuthServiceImpl(UserMapper userMapper, UserTokenMapper userTokenMapper) {
        this.userMapper = userMapper;
        this.userTokenMapper = userTokenMapper;
    }

    @Override
    public LoginVO wxLogin(WxLoginDTO dto) {
        String openid = resolveOpenid(dto.getCode());
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getOpenid, openid));
        LocalDateTime now = LocalDateTime.now();
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname("新用户");
            user.setAvatarUrl("");
            user.setGender(0);
            user.setCreditScore(100);
            user.setLoginType("WECHAT");
            user.setProfileCompleted(0);
            user.setStatus(1);
            user.setLastLoginTime(now);
            userMapper.insert(user);
        } else {
            if (user.getStatus() != null && user.getStatus() != 1) {
                throw new IllegalArgumentException("账号不可用");
            }
            user.setLastLoginTime(now);
            userMapper.updateById(user);
        }

        UserToken userToken = new UserToken();
        userToken.setUserId(user.getId());
        userToken.setToken(UUID.randomUUID().toString().replace("-", ""));
        userToken.setExpireTime(now.plusDays(tokenExpireDays));
        userTokenMapper.insert(userToken);

        LoginVO vo = new LoginVO();
        vo.setToken(userToken.getToken());
        vo.setUserInfo(toVO(user));
        return vo;
    }

    @Override
    public UserVO me() {
        User user = userMapper.selectById(LoginUserHolder.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return toVO(user);
    }

    @Override
    public void logout() {
        String token = LoginUserHolder.getToken();
        if (StringUtils.hasText(token)) {
            userTokenMapper.delete(new LambdaQueryWrapper<UserToken>().eq(UserToken::getToken, token));
        }
    }

    @Override
    public UserVO updateProfile(ProfileUpdateDTO dto) {
        User user = userMapper.selectById(LoginUserHolder.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        BeanUtils.copyProperties(dto, user);
        user.setProfileCompleted(isProfileCompleted(user) ? 1 : 0);
        userMapper.updateById(user);
        return toVO(user);
    }

    private String resolveOpenid(String code) {
        if ("wechat".equalsIgnoreCase(authMode)) {
            throw new IllegalArgumentException("真实微信登录暂未配置，请使用 mock 模式");
        }
        return switch (code) {
            case "dev_ouyang" -> "mock_ouyang";
            case "dev_linyi" -> "mock_linyi";
            case "dev_chengxi" -> "mock_chengxi";
            default -> "mock_openid_" + code;
        };
    }

    private boolean isProfileCompleted(User user) {
        return StringUtils.hasText(user.getNickname())
                && StringUtils.hasText(user.getSchool())
                && StringUtils.hasText(user.getCollege())
                && StringUtils.hasText(user.getGrade())
                && StringUtils.hasText(user.getTags());
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
