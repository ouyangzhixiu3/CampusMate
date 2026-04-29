package com.campusmate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusmate.dto.PostCreateDTO;
import com.campusmate.entity.PartnerPost;
import com.campusmate.vo.JoinVO;
import com.campusmate.vo.PostMemberVO;
import com.campusmate.vo.PostVO;

import java.util.List;

public interface PostService extends IService<PartnerPost> {

    List<PostVO> listPosts(String category, String keyword);

    PostVO getPostDetail(Long id);

    PostVO createPost(PostCreateDTO dto);

    PartnerPost refreshPostTimeStatus(PartnerPost post);

    PostVO toVO(PartnerPost post);

    List<JoinVO> listApplications(Long postId, Long userId);

    void cancelPost(Long postId, Long userId);

    void finishPost(Long postId, Long userId);

    PostMemberVO listMembers(Long postId);
}
