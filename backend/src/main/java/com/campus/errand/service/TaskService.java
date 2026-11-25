package com.campus.errand.service;

import com.campus.errand.common.PageResult;
import com.campus.errand.entity.Order;
import com.campus.errand.entity.Task;
import com.campus.errand.mapper.OrderMapper;
import com.campus.errand.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class TaskService {

    @Resource
    private TaskMapper taskMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private OrderService orderService;

    @Resource
    private WalletService walletService;

    public PageResult<Task> list(String title, String taskType, Integer status,
                                  Long userId, Long accepterId, int page, int size) {
        int offset = (page - 1) * size;
        List<Task> list = taskMapper.selectList(title, taskType, status, userId, accepterId, offset, size);
        long total = taskMapper.countList(title, taskType, status, userId, accepterId);
        return new PageResult<>(list, total);
    }

    public Task getById(Long id) {
        return taskMapper.selectById(id);
    }

    @Transactional
    public void save(Task task, String payPassword) {
        walletService.payForTask(task.getUserId(), task.getReward(), payPassword);
        task.setStatus(0);
        taskMapper.insert(task);
    }

    @Transactional
    public void accept(Long taskId, Long accepterId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) throw new RuntimeException("任务不存在");
        if (task.getStatus() != 0) throw new RuntimeException("该任务已被接单或已结束");
        if (task.getUserId().equals(accepterId)) throw new RuntimeException("不能接自己发布的任务");

        Date now = new Date();
        taskMapper.updateStatus(taskId, 2, accepterId, now, null);

        String verifyCode = String.valueOf((int)(Math.random() * 900000) + 100000);
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setTaskId(taskId);
        order.setUserId(task.getUserId());
        order.setAccepterId(accepterId);
        order.setAmount(task.getReward());
        order.setStatus(1);
        order.setVerifyCode(verifyCode);
        order.setPayTime(now);
        orderMapper.insert(order);
    }

    @Transactional
    public void cancel(Long taskId, Long userId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) throw new RuntimeException("任务不存在");
        if (task.getStatus() >= 3) throw new RuntimeException("任务已结束，无法取消");
        if (!task.getUserId().equals(userId)) throw new RuntimeException("只有发布者可以取消任务");

        Order order = orderMapper.selectByTaskId(taskId);
        if (order != null && (order.getStatus() == 1)) {
            orderService.cancelAndRefund(order.getId());
        }
        if (task.getStatus() == 0) {
            walletService.refund(userId, task.getReward(), "发布任务退款");
        }
        taskMapper.updateStatus(taskId, 4, null, null, null);
    }

    private String generateOrderNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String time = sdf.format(new Date());
        int rand = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "ORD" + time + rand;
    }
}
