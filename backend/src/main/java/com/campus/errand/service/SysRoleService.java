package com.campus.errand.service;

import com.campus.errand.common.PageResult;
import com.campus.errand.entity.SysRole;
import com.campus.errand.mapper.SysRoleMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 角色服务
 */
@Service
public class SysRoleService {

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Resource
    private com.campus.errand.mapper.SysUserRoleMapper sysUserRoleMapper;

    public PageResult<SysRole> list(String roleName, Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<SysRole> list = sysRoleMapper.selectList(roleName, status, offset, size);
        long total = sysRoleMapper.countList(roleName, status);
        return new PageResult<>(list, total);
    }

    public SysRole getById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role != null) {
            role.setMenuIds(sysRoleMapper.selectMenuIdsByRoleId(id));
        }
        return role;
    }

    @Transactional
    public void save(SysRole role) {
        if (role.getId() == null) {
            sysRoleMapper.insert(role);
        } else {
            sysRoleMapper.update(role);
        }
    }

    /**
     * 为角色分配菜单 - 隐藏菜单管理选项(id=6)
     */
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        sysRoleMapper.deleteRoleMenuByRoleId(roleId);
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                // 隐藏菜单管理选项，不分配id=6的菜单
                if (menuId != 6) {
                    sysRoleMapper.insertRoleMenu(roleId, menuId);
                }
            }
        }
    }

    public void delete(Long id) {
        sysRoleMapper.deleteRoleMenuByRoleId(id);
        sysUserRoleMapper.deleteByRoleId(id);
        sysRoleMapper.deleteById(id);
    }
}
