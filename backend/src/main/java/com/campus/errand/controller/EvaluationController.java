package com.campus.errand.controller;

import com.campus.errand.common.PageResult;
import com.campus.errand.common.Result;
import com.campus.errand.entity.Evaluation;
import com.campus.errand.service.EvaluationService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {

    @Resource
    private EvaluationService evaluationService;

    @GetMapping("/list")
    public Result<PageResult<Evaluation>> list(
            @RequestParam(defaultValue = "") String content,
            @RequestParam(required = false) Integer score,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Evaluation> result = evaluationService.list(content, score, page, size);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Evaluation> getById(@PathVariable Long id) {
        return Result.success(evaluationService.getById(id));
    }

    @GetMapping("/by-order")
    public Result<Evaluation> getByOrderId(@RequestParam Long orderId) {
        return Result.success(evaluationService.getByOrderId(orderId));
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody Evaluation evaluation) {
        try {
            evaluationService.create(evaluation);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my")
    public Result<PageResult<Evaluation>> myEvaluations(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(evaluationService.myEvaluations(userId, page, size));
    }
}
