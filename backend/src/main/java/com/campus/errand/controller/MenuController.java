package com.campus.errand.controller;

import com.campus.errand.common.Result;
import com.campus.errand.entity.SysMenu;
import com.campus.errand.security.LoginUser;
import com.campus.errand.service.SysMenuService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Resource
    private SysMenuService sysMenuService;

    /**
     * 根据当前用户角色获取菜单树 - 动态路由
     */
    @GetMapping("/tree")
    public Result<List<SysMenu>> getMenuTree(@AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error(401, "未登录");
        }
        List<SysMenu> tree = sysMenuService.getMenuTreeByUserId(loginUser.getUserId());
        return Result.success(tree);
    }

    /**
     * 获取分配菜单用的树(隐藏菜单管理)
     */
    @GetMapping("/tree/assign")
    public Result<List<SysMenu>> getMenuTreeForAssign(@RequestParam(required = false) Long roleId) {
        List<SysMenu> tree = sysMenuService.getMenuTreeForAssign(roleId);
        return Result.success(tree);
    }

    /**
     * 获取所有菜单树 - 菜单管理
     */
    @GetMapping("/list")
    public Result<List<SysMenu>> getAllMenuTree() {
        return Result.success(sysMenuService.getAllMenuTree());
    }

    /**
     * 根据ID获取菜单
     */
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        return Result.success(sysMenuService.getById(id));
    }

    /**
     * 新增或修改菜单
     */
    @PostMapping("/save")
    public Result<Void> save(@RequestBody SysMenu menu) {
        sysMenuService.save(menu);
        return Result.success(null);
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        return Result.success(null);
    }
}
