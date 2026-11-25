package com.campus.errand.controller;

import com.campus.errand.common.Result;
import com.campus.errand.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 首页数据统计控制器
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Resource
    private StatisticsService statisticsService;

    /**
     * 获取首页统计数据(5-7个图表)
     */
    @GetMapping("/data")
    public Result<Map<String, Object>> getDashboardData() {
        Map<String, Object> data = statisticsService.getDashboardData();
        return Result.success(data);
    }
}
