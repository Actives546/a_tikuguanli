package com.tikuguanli.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tikuguanli.common.Result;
import com.tikuguanli.entity.Role;
import com.tikuguanli.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/page")
    public Result<Page<Role>> pageRoles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Integer status) {
        Page<Role> page = roleService.pageRoles(pageNum, pageSize, name, code, status);
        return Result.success(page);
    }

    @GetMapping("/list")
    public Result<List<Role>> listRoles() {
        List<Role> roles = roleService.listAll();
        return Result.success(roles);
    }

    @GetMapping("/{id}")
    public Result<Role> getRole(@PathVariable Long id) {
        Role role = roleService.getById(id);
        if (role == null || role.getDeleted() == 1) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }

    @PostMapping
    public Result<String> createRole(@Valid @RequestBody Role role) {
        roleService.createRole(role);
        return Result.success("创建成功");
    }

    @PutMapping
    public Result<String> updateRole(@Valid @RequestBody Role role) {
        roleService.updateRole(role);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}/menu-ids")
    public Result<List<Long>> getMenuIds(@PathVariable Long id) {
        List<Long> menuIds = roleService.getMenuIdsByRoleId(id);
        return Result.success(menuIds);
    }

    @PostMapping("/assign-permission")
    public Result<String> assignPermission(@RequestBody Map<String, Object> params) {
        Long roleId = ((Number) params.get("roleId")).longValue();
        @SuppressWarnings("unchecked")
        List<Long> menuIds = (List<Long>) params.get("menuIds");
        roleService.assignPermission(roleId, menuIds);
        return Result.success("权限分配成功");
    }
}
