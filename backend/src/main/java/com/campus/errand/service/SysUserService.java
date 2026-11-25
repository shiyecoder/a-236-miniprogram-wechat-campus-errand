package com.campus.errand.service;

import com.campus.errand.common.PageResult;
import com.campus.errand.entity.SysUser;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.mapper.SysUserRoleMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 系统用户服务
 */
@Service
public class SysUserService {

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    public SysUser getById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user != null) {
            user.setRoles(sysUserMapper.selectRolesByUserId(id));
        }
        return user;
    }

    public PageResult<SysUser> list(String username, Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<SysUser> list = sysUserMapper.selectList(username, status, offset, size);
        long total = sysUserMapper.countList(username, status);
        return new PageResult<>(list, total);
    }

    @Transactional
    public void save(SysUser user) {
        if (user.getId() == null) {
            if (sysUserMapper.selectByUsername(user.getUsername()) != null) {
                throw new RuntimeException("用户名已存在");
            }
            user.setPassword(passwordEncoder.encode(user.getPassword() != null ? user.getPassword() : "123456"));
            sysUserMapper.insert(user);
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                for (com.campus.errand.entity.SysRole role : user.getRoles()) {
                    if (role.getId() != null) {
                        sysUserRoleMapper.insert(user.getId(), role.getId());
                    }
                }
            }
        } else {
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            } else {
                user.setPassword(null); // 不更新密码
            }
            sysUserMapper.update(user);
            sysUserRoleMapper.deleteByUserId(user.getId());
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                for (com.campus.errand.entity.SysRole role : user.getRoles()) {
                    if (role.getId() != null) {
                        sysUserRoleMapper.insert(user.getId(), role.getId());
                    }
                }
            }
        }
    }

    @Transactional
    public void updatePassword(Long id, String newPassword) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.update(user);
    }

    public void delete(Long id) {
        sysUserRoleMapper.deleteByUserId(id);
        sysUserMapper.deleteById(id);
    }
}
