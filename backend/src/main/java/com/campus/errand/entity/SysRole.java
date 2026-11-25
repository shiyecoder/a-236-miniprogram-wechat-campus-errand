package com.campus.errand.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 角色实体类
 */
@Data
public class SysRole {
    private Long id;
    private String roleName;
    private String roleCode;
    private Integer status;
    private Date createTime;
    private Date updateTime;
    private String remark;
    /** 角色拥有的菜单ID列表 */
    private List<Long> menuIds;
}
