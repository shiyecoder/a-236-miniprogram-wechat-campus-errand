package com.campus.errand.service;

import com.campus.errand.common.PageResult;
import com.campus.errand.entity.Order;
import com.campus.errand.entity.Task;
import com.campus.errand.mapper.OrderMapper;
import com.campus.errand.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private TaskMapper taskMapper;

    @Resource
    private WalletService walletService;

    public PageResult<Order> list(String orderNo, Integer status, Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<Order> list = orderMapper.selectList(orderNo, status, userId, offset, size);
        long total = orderMapper.countList(orderNo, status, userId);
        return new PageResult<>(list, total);
    }

    public Order getById(Long id) {
        return orderMapper.selectById(id);
    }

    public void create(Order order) {
        orderMapper.insert(order);
    }

    public void updateStatus(Long id, Integer status) {
        orderMapper.updateStatus(id, status);
    }

    @Transactional
    public void completeByVerifyCode(Long orderId, String verifyCode, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 1) throw new RuntimeException("订单状态不允许完成");
        if (!order.getAccepterId().equals(userId)) throw new RuntimeException("只有接单人可以核销");
        if (order.getVerifyCode() == null || !order.getVerifyCode().equals(verifyCode)) {
            throw new RuntimeException("核销码错误");
        }
        orderMapper.completeOrder(orderId, null, new Date());
        taskMapper.updateStatus(order.getTaskId(), 3, null, null, new Date());
        walletService.addIncome(order.getAccepterId(), order.getAmount(), order.getOrderNo());
    }

    @Transactional
    public void completeByPhoto(Long orderId, String photoUrl, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 1) throw new RuntimeException("订单状态不允许完成");
        if (!order.getAccepterId().equals(userId)) throw new RuntimeException("只有接单人可以完成");
        orderMapper.completeOrder(orderId, photoUrl, new Date());
        taskMapper.updateStatus(order.getTaskId(), 3, null, null, new Date());
        walletService.addIncome(order.getAccepterId(), order.getAmount(), order.getOrderNo());
    }

    public void updateLocation(Long orderId, BigDecimal latitude, BigDecimal longitude) {
        orderMapper.updateLocation(orderId, latitude, longitude, new Date());
    }

    private final Map<Long, Thread> mockThreads = new ConcurrentHashMap<>();

    public void ensureMockLocation(Long orderId) {
        if (mockThreads.containsKey(orderId)) return;

        double[][] path = {
            {36.0065, 103.9625}, {36.0068, 103.9628}, {36.0070, 103.9632},
            {36.0073, 103.9635}, {36.0075, 103.9638}, {36.0078, 103.9641},
            {36.0080, 103.9644}, {36.0082, 103.9647}, {36.0084, 103.9650},
            {36.0086, 103.9653}, {36.0087, 103.9655}, {36.0089, 103.9658},
            {36.0091, 103.9661}, {36.0093, 103.9664}, {36.0095, 103.9667},
            {36.0097, 103.9670}, {36.0099, 103.9673}, {36.0101, 103.9676},
            {36.0103, 103.9679}, {36.0105, 103.9682}, {36.0107, 103.9685},
            {36.0109, 103.9688}, {36.0110, 103.9690}, {36.0112, 103.9693},
        };

        Thread thread = new Thread(() -> {
            try {
                for (double[] p : path) {
                    double jitter = (Math.random() - 0.5) * 0.0003;
                    orderMapper.updateLocation(orderId,
                        BigDecimal.valueOf(p[0] + jitter),
                        BigDecimal.valueOf(p[1] + jitter), new Date());
                    Thread.sleep(3000);
                }
                for (int i = path.length - 1; i >= 0; i--) {
                    double jitter = (Math.random() - 0.5) * 0.0003;
                    orderMapper.updateLocation(orderId,
                        BigDecimal.valueOf(path[i][0] + jitter),
                        BigDecimal.valueOf(path[i][1] + jitter), new Date());
                    Thread.sleep(3000);
                }
            } catch (InterruptedException ignored) {
            } finally {
                mockThreads.remove(orderId);
            }
        });
        thread.setDaemon(true);
        mockThreads.put(orderId, thread);
        thread.start();
    }

    @Transactional
    public void cancelAndRefund(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) return;
        if (order.getStatus() == 1) {
            walletService.refund(order.getUserId(), order.getAmount(), order.getOrderNo());
        }
        orderMapper.updateStatus(orderId, 4);
    }
}
