package com.campusmate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusmate.dto.JoinCreateDTO;
import com.campusmate.entity.PartnerJoin;
import com.campusmate.vo.JoinVO;

public interface JoinService extends IService<PartnerJoin> {

    JoinVO joinPost(Long postId, JoinCreateDTO dto);

    JoinVO approveJoin(Long joinId, Long userId);

    JoinVO rejectJoin(Long joinId, Long userId);

    JoinVO quitJoin(Long joinId, Long userId);

    JoinVO withdrawJoin(Long joinId, Long userId);

    JoinVO toVO(PartnerJoin join);
}
