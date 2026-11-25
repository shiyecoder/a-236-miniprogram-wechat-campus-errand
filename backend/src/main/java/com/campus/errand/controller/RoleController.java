package com.campus.errand.controller;

import com.campus.errand.common.PageResult;
import com.campus.errand.common.Result;
import com.campus.errand.entity.SysRole;
import com.campus.errand.service.SysRoleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Resource
    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "") String roleName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<SysRole> result = sysRoleService.list(roleName, status, page, size);
        return Result.success(result);
    }

    /**
     * 根据ID获取角色(含菜单ID)
     */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        return Result.success(sysRoleService.getById(id));
    }

    /**
     * 新增或修改角色
     */
    @PostMapping("/save")
    public Result<Void> save(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success(null);
    }

    /**
     * 为角色分配菜单
     */
    @PostMapping("/assignMenu")
    public Result<Void> assignMenu(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        @SuppressWarnings("unchecked")
        List<Number> menuIds = (List<Number>) params.get("menuIds");
        List<Long> ids = new ArrayList<>();
        if (menuIds != null) {
            for (Number n : menuIds) {
                ids.add(n.longValue());
            }
        }
        sysRoleService.assignMenus(roleId, ids);
        return Result.success(null);
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        return Result.success(null);
    }
}
