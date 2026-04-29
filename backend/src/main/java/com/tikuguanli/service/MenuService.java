package com.tikuguanli.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tikuguanli.entity.Menu;

import java.util.List;

public interface MenuService extends IService<Menu> {

    List<Menu> getMenuTree();

    List<Menu> getUserMenus(Long userId);

    List<String> getUserPermissions(Long userId);

    boolean createMenu(Menu menu);

    boolean updateMenu(Menu menu);

    boolean deleteMenu(Long id);

    List<Menu> getMenusByRoleId(Long roleId);
}
