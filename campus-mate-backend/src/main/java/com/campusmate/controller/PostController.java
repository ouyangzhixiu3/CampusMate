package com.campusmate.controller;

import com.campusmate.auth.LoginUserHolder;
import com.campusmate.common.Result;
import com.campusmate.dto.PostCreateDTO;
import com.campusmate.service.PostService;
import com.campusmate.vo.JoinVO;
import com.campusmate.vo.PostMemberVO;
import com.campusmate.vo.PostVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public Result<List<PostVO>> listPosts(@RequestParam(required = false) String category,
                                          @RequestParam(required = false) String keyword) {
        return Result.success(postService.listPosts(category, keyword));
    }

    @GetMapping("/{id}")
    public Result<PostVO> detail(@PathVariable Long id) {
        return Result.success(postService.getPostDetail(id));
    }

    @PostMapping
    public Result<PostVO> create(@Valid @RequestBody PostCreateDTO dto) {
        dto.setUserId(LoginUserHolder.getUserId());
        return Result.success(postService.createPost(dto));
    }

    @GetMapping("/{postId}/applications")
    public Result<List<JoinVO>> applications(@PathVariable Long postId) {
        return Result.success(postService.listApplications(postId, LoginUserHolder.getUserId()));
    }

    @PutMapping("/{postId}/cancel")
    public Result<Void> cancel(@PathVariable Long postId) {
        postService.cancelPost(postId, LoginUserHolder.getUserId());
        return Result.success();
    }

    @PutMapping("/{postId}/finish")
    public Result<Void> finish(@PathVariable Long postId) {
        postService.finishPost(postId, LoginUserHolder.getUserId());
        return Result.success();
    }

    @GetMapping("/{postId}/members")
    public Result<PostMemberVO> members(@PathVariable Long postId) {
        return Result.success(postService.listMembers(postId));
    }
}
