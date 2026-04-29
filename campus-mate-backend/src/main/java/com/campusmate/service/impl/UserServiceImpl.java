package com.campusmate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusmate.common.StatusConstants;
import com.campusmate.dto.LoginDTO;
import com.campusmate.dto.UserUpdateDTO;
import com.campusmate.entity.PartnerJoin;
import com.campusmate.entity.PartnerPost;
import com.campusmate.entity.User;
import com.campusmate.mapper.UserMapper;
import com.campusmate.service.JoinService;
import com.campusmate.service.NotificationService;
import com.campusmate.service.PostService;
import com.campusmate.service.UserService;
import com.campusmate.vo.JoinVO;
import com.campusmate.vo.NotificationVO;
import com.campusmate.vo.PostVO;
import com.campusmate.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PostService postService;
    private final JoinService joinService;
    private final NotificationService notificationService;

    public UserServiceImpl(@Lazy PostService postService,
                           @Lazy JoinService joinService,
                           NotificationService notificationService) {
        this.postService = postService;
        this.joinService = joinService;
        this.notificationService = notificationService;
    }

    @Override
    public UserVO mockLogin(LoginDTO dto) {
        String nickname = dto.getNickname().trim();
        String openid = mockOpenid(nickname);
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getOpenid, openid), false);
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname(nickname);
            user.setAvatarUrl("");
            user.setSchool("深圳技术大学");
            user.setGender(0);
            user.setCreditScore(100);
            save(user);
        } else {
            boolean needUpdate = false;
            if (user.getSchool() == null) {
                user.setSchool("深圳技术大学");
                needUpdate = true;
            }
            if (user.getGender() == null) {
                user.setGender(0);
                needUpdate = true;
            }
            if (user.getCreditScore() == null) {
                user.setCreditScore(100);
                needUpdate = true;
            }
            if (needUpdate) {
                updateById(user);
            }
        }
        return toVO(user);
    }

    @Override
    public UserVO getUserInfo(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return toVO(user);
    }

    @Override
    public UserVO updateUserInfo(Long id, UserUpdateDTO dto) {
        User user = getById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        BeanUtils.copyProperties(dto, user);
        if (user.getGender() == null) {
            user.setGender(0);
        }
        updateById(user);
        return toVO(user);
    }

    @Override
    public List<PostVO> getMyPosts(Long userId) {
        if (getById(userId) == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        List<PartnerPost> posts = postService.list(new LambdaQueryWrapper<PartnerPost>()
                .eq(PartnerPost::getUserId, userId)
                .orderByDesc(PartnerPost::getCreateTime));
        return posts.stream().map(postService::toVO).toList();
    }

    @Override
    public List<PostVO> getMyJoins(Long userId) {
        if (getById(userId) == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        List<PartnerPost> ownedPosts = postService.list(new LambdaQueryWrapper<PartnerPost>()
                .eq(PartnerPost::getUserId, userId));
        List<PartnerJoin> joins = joinService.list(new LambdaQueryWrapper<PartnerJoin>()
                .eq(PartnerJoin::getUserId, userId)
                .eq(PartnerJoin::getStatus, StatusConstants.JOIN_APPROVED));

        // “我的加入”按产品口径表示我参与的活动：发布人天然是成员，审核通过的申请人也是成员。
        Map<Long, PartnerPost> postMap = new LinkedHashMap<>();
        ownedPosts.forEach(post -> postMap.put(post.getId(), post));
        joins.stream()
                .map(join -> postService.getById(join.getPostId()))
                .filter(post -> post != null)
                .forEach(post -> postMap.putIfAbsent(post.getId(), post));
        return postMap.values().stream()
                .sorted(Comparator.comparing(PartnerPost::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(postService::toVO)
                .toList();
    }

    @Override
    public List<JoinVO> getMyApplications(Long userId) {
        if (getById(userId) == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return joinService.list(new LambdaQueryWrapper<PartnerJoin>()
                        .eq(PartnerJoin::getUserId, userId)
                        .orderByDesc(PartnerJoin::getCreateTime))
                .stream()
                .map(joinService::toVO)
                .toList();
    }

    @Override
    public List<NotificationVO> getNotifications(Long userId) {
        if (getById(userId) == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return notificationService.listUserNotifications(userId);
    }

    @Override
    public void readAllNotifications(Long userId) {
        if (getById(userId) == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        notificationService.markAllRead(userId);
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    private String mockOpenid(String nickname) {
        return switch (nickname) {
            case "欧阳同学" -> "mock_ouyang";
            case "林一同学" -> "mock_linyi";
            case "程曦同学" -> "mock_chengxi";
            default -> "mock_" + Math.abs(nickname.hashCode());
        };
    }
}
