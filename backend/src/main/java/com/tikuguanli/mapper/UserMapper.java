package com.tikuguanli.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tikuguanli.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
