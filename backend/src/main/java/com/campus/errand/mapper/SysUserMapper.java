package com.campus.errand.mapper;

import com.campus.errand.entity.SysRole;
import com.campus.errand.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统用户Mapper接口
 */
@Mapper
public interface SysUserMapper {
    SysUser selectByUsername(@Param("username") String username);
    SysUser selectById(@Param("id") Long id);
    List<SysUser> selectList(@Param("username") String username, @Param("status") Integer status,
                             @Param("offset") int offset, @Param("limit") int limit);
    long countList(@Param("username") String username, @Param("status") Integer status);
    int insert(SysUser user);
    int update(SysUser user);
    int deleteById(@Param("id") Long id);
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);
    int updatePayPassword(@Param("id") Long id, @Param("payPassword") String payPassword);
}
