package com.campus.errand.controller;

import com.campus.errand.common.PageResult;
import com.campus.errand.common.Result;
import com.campus.errand.entity.Task;
import com.campus.errand.service.TaskService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/task")
public class TaskController {

    @Resource
    private TaskService taskService;

    @GetMapping("/list")
    public Result<PageResult<Task>> list(
            @RequestParam(defaultValue = "") String title,
            @RequestParam(required = false) String taskType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long accepterId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Task> result = taskService.list(title, taskType, status, userId, accepterId, page, size);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Task> getById(@PathVariable Long id) {
        return Result.success(taskService.getById(id));
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody Map<String, Object> body) {
        try {
            Task task = new Task();
            task.setUserId(Long.parseLong(String.valueOf(body.get("userId"))));
            task.setTitle((String) body.get("title"));
            task.setDescription((String) body.get("description"));
            task.setTaskType((String) body.get("taskType"));
            task.setReward(new java.math.BigDecimal(String.valueOf(body.get("reward"))));
            task.setPickupAddress((String) body.get("pickupAddress"));
            task.setDeliveryAddress((String) body.get("deliveryAddress"));
            String payPassword = (String) body.get("payPassword");
            taskService.save(task, payPassword);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/accept")
    public Result<Void> accept(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        Long accepterId = body.get("accepterId");
        if (accepterId == null) {
            return Result.error("缺少接单人ID");
        }
        try {
            taskService.accept(id, accepterId);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        Long userId = body.get("userId");
        if (userId == null) {
            return Result.error("缺少用户ID");
        }
        try {
            taskService.cancel(id, userId);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
