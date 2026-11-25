package com.campus.errand.service;

import com.campus.errand.mapper.StatisticsMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 统计服务 - 首页数据图表
 */
@Service
public class StatisticsService {

    @Resource
    private StatisticsMapper statisticsMapper;

    /**
     * 获取首页所有统计数据
     */
    public Map<String, Object> getDashboardData() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", statisticsMapper.countUsers());
        data.put("taskCount", statisticsMapper.countTasks());
        data.put("orderCount", statisticsMapper.countOrders());
        data.put("orderAmount", statisticsMapper.sumOrderAmount());
        data.put("tasksByType", formatTaskTypeData(statisticsMapper.countTasksByType()));
        data.put("tasksByStatus", formatTaskStatusData(statisticsMapper.countTasksByStatus()));
        data.put("ordersByStatus", formatOrderStatusData(statisticsMapper.countOrdersByStatus()));
        data.put("tasksByDay", statisticsMapper.countTasksByDay(7));
        data.put("ordersByDay", statisticsMapper.countOrdersByDay(7));
        data.put("amountByDay", statisticsMapper.sumOrderAmountByDay(7));
        return data;
    }

    private List<Map<String, Object>> formatTaskTypeData(List<Map<String, Object>> list) {
        if (list == null) return List.of();
        return list.stream().map(m -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", getTaskTypeName(String.valueOf(m.get("name"))));
            item.put("value", m.get("value"));
            return item;
        }).collect(Collectors.toList());
    }

    private List<Map<String, Object>> formatTaskStatusData(List<Map<String, Object>> list) {
        if (list == null) return List.of();
        return list.stream().map(m -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", getTaskStatusName(m.get("name")));
            item.put("value", m.get("value"));
            return item;
        }).collect(Collectors.toList());
    }

    private List<Map<String, Object>> formatOrderStatusData(List<Map<String, Object>> list) {
        if (list == null) return List.of();
        return list.stream().map(m -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", getOrderStatusName(m.get("name")));
            item.put("value", m.get("value"));
            return item;
        }).collect(Collectors.toList());
    }

    private String getTaskTypeName(String type) {
        return switch (type != null ? type : "") {
            case "delivery" -> "代取快递";
            case "express" -> "代寄快递";
            case "buy" -> "代购";
            default -> "其他";
        };
    }

    private String getTaskStatusName(Object status) {
        if (status == null) return "未知";
        int s = status instanceof Number ? ((Number) status).intValue() : Integer.parseInt(String.valueOf(status));
        return switch (s) {
            case 0 -> "待接单";
            case 1 -> "已接单";
            case 2 -> "进行中";
            case 3 -> "已完成";
            case 4 -> "已取消";
            default -> "未知";
        };
    }

    private String getOrderStatusName(Object status) {
        if (status == null) return "未知";
        int s = status instanceof Number ? ((Number) status).intValue() : Integer.parseInt(String.valueOf(status));
        return switch (s) {
            case 0 -> "待支付";
            case 1 -> "已支付";
            case 2 -> "已完成";
            case 3 -> "已退款";
            case 4 -> "已取消";
            default -> "未知";
        };
    }
}
