package com.campus.errand.mapper;

import com.campus.errand.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Mapper
public interface OrderMapper {
    List<Order> selectList(@Param("orderNo") String orderNo, @Param("status") Integer status,
                           @Param("userId") Long userId,
                           @Param("offset") int offset, @Param("limit") int limit);
    long countList(@Param("orderNo") String orderNo, @Param("status") Integer status,
                   @Param("userId") Long userId);
    Order selectById(@Param("id") Long id);
    Order selectByTaskId(@Param("taskId") Long taskId);
    int insert(Order order);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int payOrder(@Param("id") Long id, @Param("verifyCode") String verifyCode, @Param("payTime") Date payTime);
    int completeOrder(@Param("id") Long id, @Param("completePhoto") String completePhoto, @Param("completeTime") Date completeTime);
    int updateLocation(@Param("id") Long id, @Param("latitude") BigDecimal latitude,
                       @Param("longitude") BigDecimal longitude, @Param("updateTime") Date updateTime);
}
