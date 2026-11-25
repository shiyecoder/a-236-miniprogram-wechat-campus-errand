package com.campus.errand.mapper;

import com.campus.errand.entity.UserWallet;
import com.campus.errand.entity.WalletLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface WalletMapper {
    UserWallet selectByUserId(@Param("userId") Long userId);
    int insertWallet(UserWallet wallet);
    int updateBalance(@Param("userId") Long userId, @Param("balance") BigDecimal balance);
    int insertLog(WalletLog log);
    List<WalletLog> selectLogList(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
    long countLogList(@Param("userId") Long userId);
}
