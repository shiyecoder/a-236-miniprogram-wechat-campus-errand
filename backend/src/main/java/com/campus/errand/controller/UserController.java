package com.campus.errand.controller;

import com.campus.errand.common.PageResult;
import com.campus.errand.common.Result;
import com.campus.errand.entity.SysUser;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.security.LoginUser;
import com.campus.errand.service.SysUserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private SysUserService sysUserService;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private com.campus.errand.service.AuthService authService;

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo(@AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error(401, "未登录");
        }
        SysUser user = sysUserMapper.selectById(loginUser.getUserId());
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(authService.buildUserInfo(user));
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "") String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<SysUser> result = sysUserService.list(username, status, page, size);
        return Result.success(result);
    }

    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(sysUserService.getById(id));
    }

    /**
     * 新增或修改用户
     */
    @PostMapping("/save")
    public Result<Void> save(@RequestBody SysUser user) {
        sysUserService.save(user);
        return Result.success(null);
    }

    /**
     * 修改密码
     */
    @PostMapping("/password")
    public Result<Void> updatePassword(@AuthenticationPrincipal LoginUser loginUser,
                                       @RequestBody Map<String, String> params) {
        String newPassword = params.get("newPassword");
        if (newPassword == null || newPassword.length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        sysUserService.updatePassword(loginUser.getUserId(), newPassword);
        return Result.success(null);
    }

    /**
     * 修改个人信息
     */
    @PostMapping("/profile")
    public Result<Void> updateProfile(@AuthenticationPrincipal LoginUser loginUser,
                                     @RequestBody SysUser user) {
        SysUser exist = sysUserMapper.selectById(loginUser.getUserId());
        if (exist == null) return Result.error("用户不存在");
        exist.setNickname(user.getNickname());
        exist.setPhone(user.getPhone());
        exist.setEmail(user.getEmail());
        exist.setAvatar(user.getAvatar());
        sysUserMapper.update(exist);
        return Result.success(null);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return Result.success(null);
    }
}
