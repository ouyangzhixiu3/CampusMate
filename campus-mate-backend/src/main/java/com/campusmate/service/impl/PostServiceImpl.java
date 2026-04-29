package com.campusmate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusmate.common.StatusConstants;
import com.campusmate.dto.PostCreateDTO;
import com.campusmate.entity.PartnerJoin;
import com.campusmate.entity.PartnerPost;
import com.campusmate.entity.User;
import com.campusmate.mapper.PartnerPostMapper;
import com.campusmate.service.JoinService;
import com.campusmate.service.NotificationService;
import com.campusmate.service.PostService;
import com.campusmate.service.UserService;
import com.campusmate.vo.JoinVO;
import com.campusmate.vo.MemberVO;
import com.campusmate.vo.PostMemberVO;
import com.campusmate.vo.PostVO;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PostServiceImpl extends ServiceImpl<PartnerPostMapper, PartnerPost> implements PostService {

    private final UserService userService;
    private final JoinService joinService;
    private final NotificationService notificationService;

    public PostServiceImpl(@Lazy UserService userService,
                           @Lazy JoinService joinService,
                           NotificationService notificationService) {
        this.userService = userService;
        this.joinService = joinService;
        this.notificationService = notificationService;
    }

    @Override
    public List<PostVO> listPosts(String category, String keyword) {
        list().forEach(this::refreshPostTimeStatus);
        LambdaQueryWrapper<PartnerPost> wrapper = new LambdaQueryWrapper<PartnerPost>()
                .in(PartnerPost::getStatus,
                        StatusConstants.POST_RECRUITING,
                        StatusConstants.POST_FULL,
                        StatusConstants.POST_ONGOING)
                .eq(StringUtils.hasText(category) && !"全部".equals(category), PartnerPost::getCategory, category)
                .and(StringUtils.hasText(keyword), w -> w.like(PartnerPost::getTitle, keyword)
                        .or()
                        .like(PartnerPost::getDescription, keyword)
                        .or()
                        .like(PartnerPost::getLocation, keyword))
                .orderByDesc(PartnerPost::getCreateTime);
        return list(wrapper).stream().map(this::toVO).toList();
    }

    @Override
    public PostVO getPostDetail(Long id) {
        PartnerPost post = getById(id);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        refreshPostTimeStatus(post);
        post.setViewCount((post.getViewCount() == null ? 0 : post.getViewCount()) + 1);
        updateById(post);
        return toVO(post);
    }

    @Override
    public PostVO createPost(PostCreateDTO dto) {
        if (userService.getById(dto.getUserId()) == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        validatePostTime(dto);
        PartnerPost post = new PartnerPost();
        BeanUtils.copyProperties(dto, post);
        if (post.getApplyDeadline() == null) {
            post.setApplyDeadline(post.getStartTime());
        }
        post.setCurrentPeople(1);
        post.setStatus(StatusConstants.POST_RECRUITING);
        post.setViewCount(0);
        save(post);
        return toVO(post);
    }

    @Override
    public PartnerPost refreshPostTimeStatus(PartnerPost post) {
        if (post == null || post.getStatus() == null) {
            return post;
        }
        if (post.getStatus() == StatusConstants.POST_FINISHED
                || post.getStatus() == StatusConstants.POST_CANCELLED) {
            return post;
        }
        LocalDateTime now = LocalDateTime.now();
        Integer nextStatus = null;
        if (post.getEndTime() != null && !now.isBefore(post.getEndTime())) {
            nextStatus = StatusConstants.POST_FINISHED;
        } else if (post.getStartTime() != null && !now.isBefore(post.getStartTime())) {
            nextStatus = StatusConstants.POST_ONGOING;
        }
        if (nextStatus != null && post.getStatus() != nextStatus) {
            post.setStatus(nextStatus);
            updateById(post);
        }
        return post;
    }

    @Override
    public PostVO toVO(PartnerPost post) {
        refreshPostTimeStatus(post);
        PostVO vo = new PostVO();
        BeanUtils.copyProperties(post, vo);
        User user = userService.getById(post.getUserId());
        vo.setPublisherName(user == null ? "未知用户" : user.getNickname());
        vo.setStatusText(statusText(post.getStatus()));
        return vo;
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case StatusConstants.POST_RECRUITING -> "招募中";
            case StatusConstants.POST_FULL -> "已满员";
            case StatusConstants.POST_FINISHED -> "已结束";
            case StatusConstants.POST_CANCELLED -> "已取消";
            case StatusConstants.POST_ONGOING -> "进行中";
            default -> "未知";
        };
    }

    @Override
    public List<JoinVO> listApplications(Long postId, Long userId) {
        PartnerPost post = requirePost(postId);
        refreshPostTimeStatus(post);
        if (!post.getUserId().equals(userId)) {
            throw new IllegalArgumentException("只有发布人可以查看申请列表");
        }
        return joinService.list(new LambdaQueryWrapper<PartnerJoin>()
                .eq(PartnerJoin::getPostId, postId)
                .orderByDesc(PartnerJoin::getCreateTime))
                .stream()
                .map(joinService::toVO)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPost(Long postId, Long userId) {
        PartnerPost post = requirePostOwner(postId, userId);
        refreshPostTimeStatus(post);
        if (post.getStatus() != null && post.getStatus() == StatusConstants.POST_CANCELLED) {
            throw new IllegalArgumentException("活动已取消");
        }
        if (post.getStatus() != null && post.getStatus() == StatusConstants.POST_FINISHED) {
            throw new IllegalArgumentException("已结束的活动不能取消");
        }
        List<PartnerJoin> pendingJoins = joinService.list(new LambdaQueryWrapper<PartnerJoin>()
                .eq(PartnerJoin::getPostId, postId)
                .eq(PartnerJoin::getStatus, StatusConstants.JOIN_PENDING));
        List<PartnerJoin> approvedJoins = joinService.list(new LambdaQueryWrapper<PartnerJoin>()
                .eq(PartnerJoin::getPostId, postId)
                .eq(PartnerJoin::getStatus, StatusConstants.JOIN_APPROVED));

        post.setStatus(StatusConstants.POST_CANCELLED);
        updateById(post);

        joinService.update(new LambdaUpdateWrapper<PartnerJoin>()
                .eq(PartnerJoin::getPostId, postId)
                .eq(PartnerJoin::getStatus, StatusConstants.JOIN_PENDING)
                .set(PartnerJoin::getStatus, StatusConstants.JOIN_CANCELLED));

        // 取消活动不修改已通过成员记录，只取消待审核申请并分别通知相关用户。
        approvedJoins.forEach(join -> notificationService.createNotification(join.getUserId(), "活动已取消",
                "你加入的搭子已取消：" + post.getTitle(), "post_cancelled", postId, join.getId()));
        pendingJoins.forEach(join -> notificationService.createNotification(join.getUserId(), "申请已自动取消",
                "活动已取消，你的申请已自动取消：" + post.getTitle(), "join_auto_cancelled", postId, join.getId()));
    }

    @Override
    public void finishPost(Long postId, Long userId) {
        PartnerPost post = requirePostOwner(postId, userId);
        refreshPostTimeStatus(post);
        if (post.getStatus() != null && post.getStatus() == StatusConstants.POST_CANCELLED) {
            throw new IllegalArgumentException("已取消的活动不能结束");
        }
        if (post.getStatus() != null && post.getStatus() == StatusConstants.POST_FINISHED) {
            throw new IllegalArgumentException("活动已结束");
        }
        post.setStatus(StatusConstants.POST_FINISHED);
        updateById(post);
        joinService.list(new LambdaQueryWrapper<PartnerJoin>()
                        .eq(PartnerJoin::getPostId, postId)
                        .eq(PartnerJoin::getStatus, StatusConstants.JOIN_APPROVED))
                .forEach(join -> notificationService.createNotification(join.getUserId(), "活动已结束",
                        "你加入的搭子已结束：" + post.getTitle(), "post_finished", postId, join.getId()));
    }

    @Override
    public PostMemberVO listMembers(Long postId) {
        PartnerPost post = requirePost(postId);
        refreshPostTimeStatus(post);
        PostMemberVO vo = new PostMemberVO();
        vo.setPublisher(toMember(userService.getById(post.getUserId()), "发布人"));
        vo.setMembers(joinService.list(new LambdaQueryWrapper<PartnerJoin>()
                        .eq(PartnerJoin::getPostId, postId)
                        .eq(PartnerJoin::getStatus, StatusConstants.JOIN_APPROVED))
                .stream()
                .map(join -> toMember(userService.getById(join.getUserId()), "成员"))
                .filter(member -> member != null)
                .toList());
        return vo;
    }

    private PartnerPost requirePost(Long postId) {
        PartnerPost post = getById(postId);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        return post;
    }

    private PartnerPost requirePostOwner(Long postId, Long userId) {
        PartnerPost post = requirePost(postId);
        if (!post.getUserId().equals(userId)) {
            throw new IllegalArgumentException("只有发布人可以操作");
        }
        return post;
    }

    private MemberVO toMember(User user, String role) {
        if (user == null) {
            return null;
        }
        MemberVO member = new MemberVO();
        member.setUserId(user.getId());
        member.setNickname(user.getNickname());
        member.setAvatarUrl(user.getAvatarUrl());
        member.setSchool(user.getSchool());
        member.setRole(role);
        return member;
    }

    private void validatePostTime(PostCreateDTO dto) {
        if (!dto.getEndTime().isAfter(dto.getStartTime())) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }
        if (dto.getApplyDeadline() != null && dto.getApplyDeadline().isAfter(dto.getStartTime())) {
            throw new IllegalArgumentException("报名截止时间不能晚于开始时间");
        }
    }
}
