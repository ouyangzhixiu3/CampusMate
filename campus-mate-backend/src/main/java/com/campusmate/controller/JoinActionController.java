package com.campusmate.controller;

import com.campusmate.auth.LoginUserHolder;
import com.campusmate.common.Result;
import com.campusmate.service.JoinService;
import com.campusmate.vo.JoinVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/joins")
public class JoinActionController {

    private final JoinService joinService;

    public JoinActionController(JoinService joinService) {
        this.joinService = joinService;
    }

    @PutMapping("/{joinId}/approve")
    public Result<JoinVO> approve(@PathVariable Long joinId) {
        return Result.success(joinService.approveJoin(joinId, LoginUserHolder.getUserId()));
    }

    @PutMapping("/{joinId}/reject")
    public Result<JoinVO> reject(@PathVariable Long joinId) {
        return Result.success(joinService.rejectJoin(joinId, LoginUserHolder.getUserId()));
    }

    @PutMapping("/{joinId}/quit")
    public Result<JoinVO> quit(@PathVariable Long joinId) {
        return Result.success(joinService.quitJoin(joinId, LoginUserHolder.getUserId()));
    }

    @PutMapping("/{joinId}/withdraw")
    public Result<JoinVO> withdraw(@PathVariable Long joinId) {
        return Result.success(joinService.withdrawJoin(joinId, LoginUserHolder.getUserId()));
    }
}
