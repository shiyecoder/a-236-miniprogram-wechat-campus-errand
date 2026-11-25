package com.campus.errand.service;

import com.campus.errand.common.PageResult;
import com.campus.errand.entity.Evaluation;
import com.campus.errand.entity.Order;
import com.campus.errand.mapper.EvaluationMapper;
import com.campus.errand.mapper.OrderMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class EvaluationService {

    @Resource
    private EvaluationMapper evaluationMapper;

    @Resource
    private OrderMapper orderMapper;

    public PageResult<Evaluation> list(String content, Integer score, int page, int size) {
        int offset = (page - 1) * size;
        List<Evaluation> list = evaluationMapper.selectList(content, score, offset, size);
        long total = evaluationMapper.countList(content, score);
        return new PageResult<>(list, total);
    }

    public Evaluation getById(Long id) {
        return evaluationMapper.selectById(id);
    }

    public Evaluation getByOrderId(Long orderId) {
        return evaluationMapper.selectByOrderId(orderId);
    }

    public void create(Evaluation evaluation) {
        Order order = orderMapper.selectById(evaluation.getOrderId());
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 2) throw new RuntimeException("只能评价已完成的订单");
        if (!order.getUserId().equals(evaluation.getUserId())) throw new RuntimeException("只有下单人可以评价");
        Evaluation existing = evaluationMapper.selectByOrderId(evaluation.getOrderId());
        if (existing != null) throw new RuntimeException("该订单已评价");
        evaluation.setTaskId(order.getTaskId());
        evaluation.setAccepterId(order.getAccepterId());
        evaluationMapper.insert(evaluation);
    }

    public PageResult<Evaluation> myEvaluations(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<Evaluation> list = evaluationMapper.selectByUserId(userId, offset, size);
        long total = evaluationMapper.countByUserId(userId);
        return new PageResult<>(list, total);
    }
}
