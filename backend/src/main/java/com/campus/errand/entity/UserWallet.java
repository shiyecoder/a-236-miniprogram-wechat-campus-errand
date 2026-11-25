package com.campus.errand.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class UserWallet {
    private Long id;
    private Long userId;
    private BigDecimal balance;
    private Date createTime;
    private Date updateTime;
}
