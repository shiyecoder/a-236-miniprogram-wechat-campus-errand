package com.campus.errand.mapper;

import com.campus.errand.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色Mapper接口
 */
@Mapper
public interface SysRoleMapper {
    List<SysRole> selectList(@Param("roleName") String roleName, @Param("status") Integer status,
                             @Param("offset") int offset, @Param("limit") int limit);
    long countList(@Param("roleName") String roleName, @Param("status") Integer status);
    SysRole selectById(@Param("id") Long id);
    int insert(SysRole role);
    int update(SysRole role);
    int deleteById(@Param("id") Long id);
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
    int deleteRoleMenuByRoleId(@Param("roleId") Long roleId);
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
}
