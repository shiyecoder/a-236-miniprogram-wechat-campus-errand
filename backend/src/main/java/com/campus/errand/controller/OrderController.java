package com.campus.errand.controller;

import com.campus.errand.common.PageResult;
import com.campus.errand.common.Result;
import com.campus.errand.entity.Order;
import com.campus.errand.entity.Task;
import com.campus.errand.service.OrderService;
import com.campus.errand.mapper.TaskMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    @Resource
    private TaskMapper taskMapper;

    @GetMapping("/list")
    public Result<PageResult<Order>> list(
            @RequestParam(defaultValue = "") String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Order> result = orderService.list(orderNo, status, userId, page, size);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Order> getById(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }

    @PostMapping("/{id}/complete-by-code")
    public Result<Void> completeByCode(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String verifyCode = body.get("verifyCode");
        Long userId = Long.parseLong(body.get("userId"));
        try {
            orderService.completeByVerifyCode(id, verifyCode, userId);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/complete-by-photo")
    public Result<Void> completeByPhoto(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String photoUrl = body.get("photoUrl");
        Long userId = Long.parseLong(body.get("userId"));
        try {
            orderService.completeByPhoto(id, photoUrl, userId);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/location")
    public Result<Void> reportLocation(@PathVariable Long id, @RequestBody Map<String, String> body) {
        BigDecimal lat = new BigDecimal(body.get("latitude"));
        BigDecimal lng = new BigDecimal(body.get("longitude"));
        orderService.updateLocation(id, lat, lng);
        return Result.success(null);
    }

    @GetMapping("/{id}/location")
    public Result<Map<String, Object>> getLocation(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order == null) return Result.error("订单不存在");
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("latitude", order.getRunnerLatitude());
        data.put("longitude", order.getRunnerLongitude());
        data.put("updateTime", order.getLocationUpdateTime());
        data.put("taskTitle", order.getTaskTitle());
        data.put("accepterNickname", order.getAccepterNickname());
        Task task = taskMapper.selectById(order.getTaskId());
        if (task != null) {
            data.put("pickupAddress", task.getPickupAddress());
            data.put("pickupLatitude", task.getPickupLatitude());
            data.put("pickupLongitude", task.getPickupLongitude());
            data.put("deliveryAddress", task.getDeliveryAddress());
            data.put("deliveryLatitude", task.getDeliveryLatitude());
            data.put("deliveryLongitude", task.getDeliveryLongitude());
        }
        return Result.success(data);
    }

    @PostMapping("/{id}/start-tracking")
    public Result<Void> startTracking(@PathVariable Long id) {
        orderService.ensureMockLocation(id);
        return Result.success(null);
    }
}
