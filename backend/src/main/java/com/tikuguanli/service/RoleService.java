package com.tikuguanli.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tikuguanli.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {

    Page<Role> pageRoles(Integer pageNum, Integer pageSize, String name, String code, Integer status);

    List<Role> listAll();

    boolean createRole(Role role);

    boolean updateRole(Role role);

    boolean deleteRole(Long id);

    boolean assignPermission(Long roleId, List<Long> menuIds);

    List<Long> getMenuIdsByRoleId(Long roleId);

    List<Role> getRolesByUserId(Long userId);
}
