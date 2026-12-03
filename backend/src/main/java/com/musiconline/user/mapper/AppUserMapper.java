package com.musiconline.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musiconline.user.entity.AppUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppUserMapper extends BaseMapper<AppUser> {
}
