package com.campusmate.controller;

import com.campusmate.auth.LoginUserHolder;
import com.campusmate.common.Result;
import com.campusmate.dto.JoinCreateDTO;
import com.campusmate.service.JoinService;
import com.campusmate.vo.JoinVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
public class JoinController {

    private final JoinService joinService;

    public JoinController(JoinService joinService) {
        this.joinService = joinService;
    }

    @PostMapping("/{postId}/join")
    public Result<JoinVO> joinPost(@PathVariable Long postId, @Valid @RequestBody JoinCreateDTO dto) {
        dto.setUserId(LoginUserHolder.getUserId());
        return Result.success(joinService.joinPost(postId, dto));
    }
}
