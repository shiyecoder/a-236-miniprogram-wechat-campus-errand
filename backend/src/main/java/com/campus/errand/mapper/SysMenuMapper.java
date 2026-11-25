package com.campus.errand.mapper;

import com.campus.errand.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单Mapper接口
 */
@Mapper
public interface SysMenuMapper {
    List<SysMenu> selectAll();
    List<SysMenu> selectByRoleId(@Param("roleId") Long roleId);
    List<SysMenu> selectByUserId(@Param("userId") Long userId);
    List<SysMenu> selectByParentId(@Param("parentId") Long parentId);
    SysMenu selectById(@Param("id") Long id);
    int insert(SysMenu menu);
    int update(SysMenu menu);
    int deleteById(@Param("id") Long id);
}
