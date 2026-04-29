package com.tikuguanli.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tikuguanli.entity.Role;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface RoleMapper extends BaseMapper<Role> {

    @Select("SELECT r.* FROM role r " +
            "INNER JOIN user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.deleted = 0")
    List<Role> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT DISTINCT r.id, r.name, r.code, r.description, r.status, r.sort, r.create_time, r.update_time, r.deleted " +
            "FROM role r " +
            "INNER JOIN role_menu rm ON r.id = rm.role_id " +
            "WHERE rm.menu_id = #{menuId} AND r.deleted = 0")
    List<Role> selectByMenuId(@Param("menuId") Long menuId);
}
