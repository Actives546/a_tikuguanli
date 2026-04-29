package com.tikuguanli.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tikuguanli.entity.Menu;
import com.tikuguanli.mapper.MenuMapper;
import com.tikuguanli.mapper.RoleMenuMapper;
import com.tikuguanli.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    private final RoleMenuMapper roleMenuMapper;

    private static final int TYPE_DIRECTORY = 1;
    private static final int TYPE_MENU = 2;
    private static final int TYPE_BUTTON = 3;

    @Override
    public List<Menu> getMenuTree() {
        List<Menu> allMenus = this.list(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getDeleted, 0)
                .orderByAsc(Menu::getSort)
                .orderByAsc(Menu::getId));

        return buildMenuTree(allMenus, 0L);
    }

    @Override
    public List<Menu> getUserMenus(Long userId) {
        List<Menu> userMenus = baseMapper.selectByUserId(userId);
        return buildMenuTree(userMenus, 0L);
    }

    @Override
    public List<String> getUserPermissions(Long userId) {
        return baseMapper.selectPermissionsByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createMenu(Menu menu) {
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }

        if (menu.getType() == null) {
            menu.setType(TYPE_MENU);
        } else {
            validateMenuType(menu.getType());
        }

        if (menu.getParentId() > 0) {
            Menu parent = this.getById(menu.getParentId());
            if (parent == null || parent.getDeleted() == 1) {
                throw new RuntimeException("父菜单不存在");
            }
            if (parent.getType() == TYPE_BUTTON) {
                throw new RuntimeException("按钮类型不能作为父菜单");
            }
        }

        if (menu.getType() == TYPE_BUTTON && menu.getParentId() == 0) {
            throw new RuntimeException("按钮类型不能作为顶级菜单");
        }

        menu.setStatus(menu.getStatus() == null ? 1 : menu.getStatus());
        menu.setSort(menu.getSort() == null ? 0 : menu.getSort());
        menu.setCreateTime(LocalDateTime.now());
        menu.setUpdateTime(LocalDateTime.now());
        menu.setDeleted(0);

        return this.save(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMenu(Menu menu) {
        Menu existing = this.getById(menu.getId());
        if (existing == null || existing.getDeleted() == 1) {
            throw new RuntimeException("菜单不存在");
        }

        if (menu.getType() != null) {
            validateMenuType(menu.getType());
        }

        if (menu.getParentId() != null) {
            if (menu.getParentId().equals(menu.getId())) {
                throw new RuntimeException("不能将自己设为父菜单");
            }
            if (menu.getParentId() > 0) {
                Menu parent = this.getById(menu.getParentId());
                if (parent == null || parent.getDeleted() == 1) {
                    throw new RuntimeException("父菜单不存在");
                }
                if (parent.getType() == TYPE_BUTTON) {
                    throw new RuntimeException("按钮类型不能作为父菜单");
                }
            }
        }

        Integer newType = menu.getType() != null ? menu.getType() : existing.getType();
        Long newParentId = menu.getParentId() != null ? menu.getParentId() : existing.getParentId();
        if (newType == TYPE_BUTTON && newParentId == 0) {
            throw new RuntimeException("按钮类型不能作为顶级菜单");
        }

        menu.setUpdateTime(LocalDateTime.now());
        return this.updateById(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMenu(Long id) {
        Menu menu = this.getById(id);
        if (menu == null || menu.getDeleted() == 1) {
            throw new RuntimeException("菜单不存在");
        }

        List<Menu> children = this.list(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getParentId, id)
                .eq(Menu::getDeleted, 0));
        if (!children.isEmpty()) {
            throw new RuntimeException("存在子菜单，不能删除");
        }

        roleMenuMapper.deleteByMenuId(id);

        menu.setDeleted(1);
        menu.setUpdateTime(LocalDateTime.now());
        return this.updateById(menu);
    }

    @Override
    public List<Menu> getMenusByRoleId(Long roleId) {
        return baseMapper.selectByRoleId(roleId);
    }

    private void validateMenuType(Integer type) {
        if (type != TYPE_DIRECTORY && type != TYPE_MENU && type != TYPE_BUTTON) {
            throw new RuntimeException("菜单类型无效，有效值：1-目录, 2-菜单, 3-按钮");
        }
    }

    private List<Menu> buildMenuTree(List<Menu> menus, Long parentId) {
        if (CollectionUtils.isEmpty(menus)) {
            return new ArrayList<>();
        }

        Map<Long, List<Menu>> menuMap = menus.stream()
                .collect(Collectors.groupingBy(m -> m.getParentId() == null ? 0L : m.getParentId()));

        List<Menu> result = menuMap.getOrDefault(parentId, new ArrayList<>());
        result.forEach(menu -> {
            List<Menu> children = buildMenuTree(menus, menu.getId());
            if (!children.isEmpty()) {
                menu.setChildren(children);
            }
        });

        return result.stream()
                .sorted((m1, m2) -> {
                    int sort1 = m1.getSort() == null ? 0 : m1.getSort();
                    int sort2 = m2.getSort() == null ? 0 : m2.getSort();
                    return sort1 - sort2;
                })
                .collect(Collectors.toList());
    }
}
