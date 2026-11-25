package com.campus.errand.service;

import com.campus.errand.entity.SysMenu;
import com.campus.errand.mapper.SysMenuMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务 - 根据角色动态获取菜单树
 */
@Service
public class SysMenuService {

    @Resource
    private SysMenuMapper sysMenuMapper;

    /**
     * 根据用户角色获取菜单树 - 用于动态路由，根据角色权限动态获取
     */
    public List<SysMenu> getMenuTreeByUserId(Long userId) {
        List<SysMenu> menus = sysMenuMapper.selectByUserId(userId);
        menus = menus.stream().filter(m -> m.getId() != 6).collect(Collectors.toList());
        return buildMenuTree(menus, 0L);
    }

    /**
     * 根据角色ID获取菜单树 - 用于分配菜单时展示(隐藏菜单管理选项id=6)
     */
    public List<SysMenu> getMenuTreeForAssign(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.selectAll();
        // 过滤掉菜单管理(id=6)，在分配菜单中隐藏
        menus = menus.stream().filter(m -> m.getId() != 6).collect(Collectors.toList());
        return buildMenuTree(menus, 0L);
    }

    /**
     * 获取所有菜单树 - 用于菜单管理
     */
    public List<SysMenu> getAllMenuTree() {
        return buildMenuTree(sysMenuMapper.selectAll(), 0L);
    }

    /**
     * 构建菜单树
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> menus, Long parentId) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (parentId.equals(menu.getParentId())) {
                List<SysMenu> children = buildMenuTree(menus, menu.getId());
                if (!children.isEmpty()) {
                    menu.setChildren(children);
                }
                tree.add(menu);
            }
        }
        return tree;
    }

    public SysMenu getById(Long id) {
        return sysMenuMapper.selectById(id);
    }

    public void save(SysMenu menu) {
        if (menu.getId() == null) {
            sysMenuMapper.insert(menu);
        } else {
            sysMenuMapper.update(menu);
        }
    }

    public void delete(Long id) {
        sysMenuMapper.deleteById(id);
    }
}
