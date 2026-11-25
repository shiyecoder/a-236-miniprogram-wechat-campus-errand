package com.campus.errand.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 系统用户实体类
 */
@Data
public class SysUser {
    private Long id;
    private String username;
    @JsonIgnore
    private String password;
    @JsonIgnore
    private String payPassword;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer status;
    private Date createTime;
    private Date updateTime;
    private String remark;
    /** 用户角色列表 */
    private List<SysRole> roles;
}
