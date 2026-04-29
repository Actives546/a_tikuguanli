package com.tikuguanli.controller;

import com.tikuguanli.common.Result;
import com.tikuguanli.entity.Menu;
import com.tikuguanli.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/tree")
    public Result<List<Menu>> getMenuTree() {
        List<Menu> menuTree = menuService.getMenuTree();
        return Result.success(menuTree);
    }

    @GetMapping("/user")
    public Result<List<Menu>> getUserMenus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Menu> menus = menuService.getUserMenus(userId);
        return Result.success(menus);
    }

    @GetMapping("/permissions")
    public Result<List<String>> getUserPermissions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<String> permissions = menuService.getUserPermissions(userId);
        return Result.success(permissions);
    }

    @GetMapping("/{id}")
    public Result<Menu> getMenu(@PathVariable Long id) {
        Menu menu = menuService.getById(id);
        if (menu == null || menu.getDeleted() == 1) {
            return Result.error("菜单不存在");
        }
        return Result.success(menu);
    }

    @PostMapping
    public Result<String> createMenu(@RequestBody Menu menu) {
        menuService.createMenu(menu);
        return Result.success("创建成功");
    }

    @PutMapping
    public Result<String> updateMenu(@RequestBody Menu menu) {
        menuService.updateMenu(menu);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteMenu(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return Result.success("删除成功");
    }

    @GetMapping("/role/{roleId}")
    public Result<List<Menu>> getMenusByRoleId(@PathVariable Long roleId) {
        List<Menu> menus = menuService.getMenusByRoleId(roleId);
        return Result.success(menus);
    }
}
