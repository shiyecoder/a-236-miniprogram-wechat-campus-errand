package com.campus.errand.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 统计数据Mapper接口 - 用于首页图表
 */
@Mapper
public interface StatisticsMapper {
    /** 用户总数 */
    long countUsers();
    /** 任务总数 */
    long countTasks();
    /** 订单总数 */
    long countOrders();
    /** 订单总金额 */
    BigDecimal sumOrderAmount();
    /** 按任务类型统计任务数量 */
    List<Map<String, Object>> countTasksByType();
    /** 按状态统计任务数量 */
    List<Map<String, Object>> countTasksByStatus();
    /** 按状态统计订单数量 */
    List<Map<String, Object>> countOrdersByStatus();
    /** 近7天每日任务数 */
    List<Map<String, Object>> countTasksByDay(@Param("days") int days);
    /** 近7天每日订单数 */
    List<Map<String, Object>> countOrdersByDay(@Param("days") int days);
    /** 近7天每日订单金额 */
    List<Map<String, Object>> sumOrderAmountByDay(@Param("days") int days);
}
