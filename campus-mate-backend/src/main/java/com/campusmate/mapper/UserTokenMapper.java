package com.campusmate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campusmate.entity.UserToken;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserTokenMapper extends BaseMapper<UserToken> {
}
