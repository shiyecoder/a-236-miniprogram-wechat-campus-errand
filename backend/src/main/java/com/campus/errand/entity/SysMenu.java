package com.campus.errand.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 菜单实体类
 */
@Data
public class SysMenu {
    private Long id;
    private Long parentId;
    private String menuName;
    private Integer menuType;
    private String path;
    private String component;
    private String icon;
    private Integer sortOrder;
    private Integer visible;
    private Integer status;
    private Date createTime;
    private Date updateTime;
    private String remark;
    /** 子菜单列表 */
    private List<SysMenu> children;
}
