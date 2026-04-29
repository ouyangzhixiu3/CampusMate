package com.campusmate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusmate.common.StatusConstants;
import com.campusmate.dto.JoinCreateDTO;
import com.campusmate.entity.PartnerJoin;
import com.campusmate.entity.PartnerPost;
import com.campusmate.entity.User;
import com.campusmate.mapper.PartnerJoinMapper;
import com.campusmate.service.JoinService;
import com.campusmate.service.NotificationService;
import com.campusmate.service.PostService;
import com.campusmate.service.UserService;
import com.campusmate.vo.JoinVO;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JoinServiceImpl extends ServiceImpl<PartnerJoinMapper, PartnerJoin> implements JoinService {

    private final PostService postService;
    private final UserService userService;
    private final NotificationService notificationService;

    public JoinServiceImpl(@Lazy PostService postService,
                           @Lazy UserService userService,
                           NotificationService notificationService) {
        this.postService = postService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JoinVO joinPost(Long postId, JoinCreateDTO dto) {
        PartnerPost post = postService.getById(postId);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        postService.refreshPostTimeStatus(post);
        if (userService.getById(dto.getUserId()) == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (post.getUserId().equals(dto.getUserId())) {
            throw new IllegalArgumentException("不能加入自己发布的帖子");
        }
        if (post.getStatus() == null || post.getStatus() != StatusConstants.POST_RECRUITING) {
            throw new IllegalArgumentException("当前帖子不可加入");
        }
        if (post.getCurrentPeople() >= post.getMaxPeople()) {
            throw new IllegalArgumentException("招募已满");
        }
        validateBeforeStartAndDeadline(post);

        PartnerJoin existingJoin = getOne(new LambdaQueryWrapper<PartnerJoin>()
                .eq(PartnerJoin::getPostId, postId)
                .eq(PartnerJoin::getUserId, dto.getUserId()), false);
        if (existingJoin != null) {
            return reapplyIfAllowed(existingJoin, post, dto.getMessage());
        }

        PartnerJoin join = new PartnerJoin();
        join.setPostId(postId);
        join.setUserId(dto.getUserId());
        join.setMessage(dto.getMessage());
        join.setStatus(StatusConstants.JOIN_PENDING);
        save(join);
        notificationService.createNotification(
                post.getUserId(),
                "新的搭子申请",
                "有人申请加入你的搭子：" + post.getTitle(),
                "join_apply",
                postId,
                join.getId());
        return toVO(join);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JoinVO approveJoin(Long joinId, Long userId) {
        PartnerJoin join = requireJoin(joinId);
        PartnerPost post = requirePostOwner(join, userId);
        postService.refreshPostTimeStatus(post);
        if (post.getStatus() == null || post.getStatus() != StatusConstants.POST_RECRUITING) {
            throw new IllegalArgumentException("当前帖子不是招募中");
        }
        if (!isBeforeStart(post)) {
            throw new IllegalArgumentException("活动开始后不能通过申请");
        }
        if (join.getStatus() == null || join.getStatus() != StatusConstants.JOIN_PENDING) {
            throw new IllegalArgumentException("只能通过待审核申请");
        }
        if (post.getCurrentPeople() >= post.getMaxPeople()) {
            throw new IllegalArgumentException("招募已满");
        }
        // 通过审核后才正式占用名额，满员时自动更新帖子状态。
        join.setStatus(StatusConstants.JOIN_APPROVED);
        updateById(join);
        int nextPeople = post.getCurrentPeople() + 1;
        post.setCurrentPeople(nextPeople);
        if (nextPeople >= post.getMaxPeople()) {
            post.setStatus(StatusConstants.POST_FULL);
        }
        postService.updateById(post);
        notificationService.createNotification(join.getUserId(), "申请已通过",
                "你的搭子申请已通过：" + post.getTitle(), "join_approved", post.getId(), join.getId());
        if (nextPeople >= post.getMaxPeople()) {
            cancelOtherPendingApplications(post, join.getId());
        }
        return toVO(join);
    }

    @Override
    public JoinVO rejectJoin(Long joinId, Long userId) {
        PartnerJoin join = requireJoin(joinId);
        PartnerPost post = requirePostOwner(join, userId);
        postService.refreshPostTimeStatus(post);
        if (join.getStatus() == null || join.getStatus() != StatusConstants.JOIN_PENDING) {
            throw new IllegalArgumentException("只能拒绝待审核申请");
        }
        join.setStatus(StatusConstants.JOIN_REJECTED);
        updateById(join);
        notificationService.createNotification(join.getUserId(), "申请已被拒绝",
                "你的搭子申请已被拒绝：" + post.getTitle(), "join_rejected", post.getId(), join.getId());
        return toVO(join);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JoinVO quitJoin(Long joinId, Long userId) {
        PartnerJoin join = requireJoin(joinId);
        if (!join.getUserId().equals(userId)) {
            throw new IllegalArgumentException("只能退出自己的搭子");
        }
        if (join.getStatus() == null || join.getStatus() != StatusConstants.JOIN_APPROVED) {
            throw new IllegalArgumentException("只有已通过的搭子可以退出");
        }
        PartnerPost post = postService.getById(join.getPostId());
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        postService.refreshPostTimeStatus(post);
        if (!isBeforeStart(post)) {
            throw new IllegalArgumentException("活动开始后不能退出");
        }
        if (post.getStatus() != null
                && (post.getStatus() == StatusConstants.POST_FINISHED
                || post.getStatus() == StatusConstants.POST_CANCELLED
                || post.getStatus() == StatusConstants.POST_ONGOING)) {
            throw new IllegalArgumentException("当前活动状态不能退出");
        }
        join.setStatus(StatusConstants.JOIN_QUIT);
        updateById(join);

        int nextPeople = Math.max(1, post.getCurrentPeople() - 1);
        post.setCurrentPeople(nextPeople);
        if (post.getStatus() != null
                && post.getStatus() == StatusConstants.POST_FULL
                && nextPeople < post.getMaxPeople()) {
            post.setStatus(StatusConstants.POST_RECRUITING);
        }
        postService.updateById(post);
        notificationService.createNotification(post.getUserId(), "成员退出",
                "有人退出了你的搭子：" + post.getTitle(), "join_quit", post.getId(), join.getId());
        return toVO(join);
    }

    @Override
    public JoinVO withdrawJoin(Long joinId, Long userId) {
        PartnerJoin join = requireJoin(joinId);
        if (!join.getUserId().equals(userId)) {
            throw new IllegalArgumentException("只能撤回自己的申请");
        }
        if (join.getStatus() == null || join.getStatus() != StatusConstants.JOIN_PENDING) {
            throw new IllegalArgumentException("只有待审核申请可以撤回");
        }
        PartnerPost post = postService.getById(join.getPostId());
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        postService.refreshPostTimeStatus(post);
        join.setStatus(StatusConstants.JOIN_CANCELLED);
        updateById(join);
        notificationService.createNotification(post.getUserId(), "申请已撤回",
                "有人撤回了搭子申请：" + post.getTitle(), "join_withdraw", post.getId(), join.getId());
        return toVO(join);
    }

    @Override
    public JoinVO toVO(PartnerJoin join) {
        JoinVO vo = new JoinVO();
        BeanUtils.copyProperties(join, vo);
        User user = userService.getById(join.getUserId());
        if (user != null) {
            vo.setApplicantName(user.getNickname());
            vo.setApplicantAvatarUrl(user.getAvatarUrl());
        }
        vo.setStatusText(statusText(join.getStatus()));
        PartnerPost post = postService.getById(join.getPostId());
        if (post != null) {
            vo.setPost(postService.toVO(post));
        }
        return vo;
    }

    private PartnerJoin requireJoin(Long joinId) {
        PartnerJoin join = getById(joinId);
        if (join == null) {
            throw new IllegalArgumentException("申请记录不存在");
        }
        return join;
    }

    private PartnerPost requirePostOwner(PartnerJoin join, Long userId) {
        PartnerPost post = postService.getById(join.getPostId());
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        postService.refreshPostTimeStatus(post);
        if (!post.getUserId().equals(userId)) {
            throw new IllegalArgumentException("只有发布人可以操作");
        }
        return post;
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case StatusConstants.JOIN_PENDING -> "待审核";
            case StatusConstants.JOIN_APPROVED -> "已通过";
            case StatusConstants.JOIN_REJECTED -> "已拒绝";
            case StatusConstants.JOIN_QUIT -> "已退出";
            case StatusConstants.JOIN_CANCELLED -> "已取消";
            default -> "未知";
        };
    }

    private void cancelOtherPendingApplications(PartnerPost post, Long approvedJoinId) {
        List<PartnerJoin> pendingJoins = list(new LambdaQueryWrapper<PartnerJoin>()
                .eq(PartnerJoin::getPostId, post.getId())
                .eq(PartnerJoin::getStatus, StatusConstants.JOIN_PENDING)
                .ne(PartnerJoin::getId, approvedJoinId));
        if (pendingJoins.isEmpty()) {
            return;
        }
        update(new LambdaUpdateWrapper<PartnerJoin>()
                .eq(PartnerJoin::getPostId, post.getId())
                .eq(PartnerJoin::getStatus, StatusConstants.JOIN_PENDING)
                .ne(PartnerJoin::getId, approvedJoinId)
                .set(PartnerJoin::getStatus, StatusConstants.JOIN_CANCELLED));
        pendingJoins.forEach(pending -> notificationService.createNotification(
                pending.getUserId(),
                "申请已自动取消",
                "该搭子已满员，你的申请已自动取消：" + post.getTitle(),
                "join_auto_cancelled",
                post.getId(),
                pending.getId()));
    }

    private JoinVO reapplyIfAllowed(PartnerJoin join, PartnerPost post, String message) {
        if (join.getStatus() == null) {
            throw new IllegalArgumentException("申请状态异常");
        }
        switch (join.getStatus()) {
            case StatusConstants.JOIN_PENDING -> throw new IllegalArgumentException("你已申请，请等待审核");
            case StatusConstants.JOIN_APPROVED -> throw new IllegalArgumentException("你已加入该搭子");
            case StatusConstants.JOIN_REJECTED -> throw new IllegalArgumentException("你的申请已被拒绝，暂不能重复申请");
            case StatusConstants.JOIN_QUIT, StatusConstants.JOIN_CANCELLED -> {
                validateBeforeStartAndDeadline(post);
                join.setStatus(StatusConstants.JOIN_PENDING);
                join.setMessage(message);
                updateById(join);
                notificationService.createNotification(
                        post.getUserId(),
                        "新的搭子申请",
                        "有人申请加入你的搭子：" + post.getTitle(),
                        "join_apply",
                        post.getId(),
                        join.getId());
                return toVO(join);
            }
            default -> throw new IllegalArgumentException("当前申请状态不可重新申请");
        }
    }

    private void validateBeforeStartAndDeadline(PartnerPost post) {
        LocalDateTime now = LocalDateTime.now();
        if (post.getApplyDeadline() != null && !now.isBefore(post.getApplyDeadline())) {
            throw new IllegalArgumentException("报名已截止");
        }
        if (post.getStartTime() != null && !now.isBefore(post.getStartTime())) {
            throw new IllegalArgumentException("活动开始后不能申请");
        }
    }

    private boolean isBeforeStart(PartnerPost post) {
        return post.getStartTime() == null || LocalDateTime.now().isBefore(post.getStartTime());
    }
}
