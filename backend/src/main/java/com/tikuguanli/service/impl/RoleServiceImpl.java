package com.tikuguanli.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tikuguanli.entity.Role;
import com.tikuguanli.entity.RoleMenu;
import com.tikuguanli.mapper.RoleMapper;
import com.tikuguanli.mapper.RoleMenuMapper;
import com.tikuguanli.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final RoleMenuMapper roleMenuMapper;

    @Override
    public Page<Role> pageRoles(Integer pageNum, Integer pageSize, String name, String code, Integer status) {
        Page<Role> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(name)) {
            wrapper.like(Role::getName, name);
        }
        if (StringUtils.hasText(code)) {
            wrapper.like(Role::getCode, code);
        }
        if (status != null) {
            wrapper.eq(Role::getStatus, status);
        }

        wrapper.eq(Role::getDeleted, 0)
                .orderByAsc(Role::getSort)
                .orderByDesc(Role::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public List<Role> listAll() {
        return this.list(new LambdaQueryWrapper<Role>()
                .eq(Role::getStatus, 1)
                .eq(Role::getDeleted, 0)
                .orderByAsc(Role::getSort));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createRole(Role role) {
        Role existing = this.getOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getCode, role.getCode())
                .eq(Role::getDeleted, 0));
        if (existing != null) {
            throw new RuntimeException("角色编码已存在");
        }

        role.setStatus(role.getStatus() == null ? 1 : role.getStatus());
        role.setSort(role.getSort() == null ? 0 : role.getSort());
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        role.setDeleted(0);

        return this.save(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRole(Role role) {
        Role existing = this.getById(role.getId());
        if (existing == null || existing.getDeleted() == 1) {
            throw new RuntimeException("角色不存在");
        }

        if (!existing.getCode().equals(role.getCode())) {
            Role codeExists = this.getOne(new LambdaQueryWrapper<Role>()
                    .eq(Role::getCode, role.getCode())
                    .ne(Role::getId, role.getId())
                    .eq(Role::getDeleted, 0));
            if (codeExists != null) {
                throw new RuntimeException("角色编码已存在");
            }
        }

        role.setUpdateTime(LocalDateTime.now());
        return this.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRole(Long id) {
        Role role = this.getById(id);
        if (role == null || role.getDeleted() == 1) {
            throw new RuntimeException("角色不存在");
        }

        if ("SUPER_ADMIN".equals(role.getCode())) {
            throw new RuntimeException("超级管理员角色不能删除");
        }

        role.setDeleted(1);
        role.setUpdateTime(LocalDateTime.now());
        return this.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignPermission(Long roleId, List<Long> menuIds) {
        Role role = this.getById(roleId);
        if (role == null || role.getDeleted() == 1) {
            throw new RuntimeException("角色不存在");
        }

        roleMenuMapper.deleteByRoleId(roleId);

        if (menuIds != null && !menuIds.isEmpty()) {
            roleMenuMapper.insertBatch(roleId, menuIds);
        }

        return true;
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        return baseMapper.selectByUserId(userId);
    }
}
