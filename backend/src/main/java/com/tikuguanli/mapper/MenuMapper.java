package com.tikuguanli.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tikuguanli.entity.Menu;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface MenuMapper extends BaseMapper<Menu> {

    @Select("SELECT DISTINCT m.* FROM menu m " +
            "INNER JOIN role_menu rm ON m.id = rm.menu_id " +
            "INNER JOIN user_role ur ON rm.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND m.status = 1 AND m.deleted = 0 " +
            "ORDER BY m.sort ASC")
    List<Menu> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT m.* FROM menu m " +
            "INNER JOIN role_menu rm ON m.id = rm.menu_id " +
            "WHERE rm.role_id = #{roleId} AND m.deleted = 0 " +
            "ORDER BY m.sort ASC")
    List<Menu> selectByRoleId(@Param("roleId") Long roleId);

    @Select("SELECT DISTINCT m.permission FROM menu m " +
            "INNER JOIN role_menu rm ON m.id = rm.menu_id " +
            "INNER JOIN user_role ur ON rm.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND m.permission IS NOT NULL AND m.permission != '' AND m.deleted = 0")
    List<String> selectPermissionsByUserId(@Param("userId") Long userId);
}
