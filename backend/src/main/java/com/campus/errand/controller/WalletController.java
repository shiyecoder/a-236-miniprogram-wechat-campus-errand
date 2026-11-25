package com.campus.errand.controller;

import com.campus.errand.common.PageResult;
import com.campus.errand.common.Result;
import com.campus.errand.entity.UserWallet;
import com.campus.errand.entity.WalletLog;
import com.campus.errand.service.WalletService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    @Resource
    private WalletService walletService;

    @GetMapping("/info")
    public Result<Map<String, Object>> info(@RequestParam Long userId) {
        UserWallet wallet = walletService.getWallet(userId);
        boolean hasPwd = walletService.hasPayPassword(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("balance", wallet.getBalance());
        data.put("hasPayPassword", hasPwd);
        return Result.success(data);
    }

    @PostMapping("/set-pay-password")
    public Result<Void> setPayPassword(@RequestBody Map<String, String> body) {
        Long userId = Long.parseLong(body.get("userId"));
        String payPassword = body.get("payPassword");
        String oldPayPassword = body.get("oldPayPassword");
        try {
            walletService.setPayPassword(userId, payPassword, oldPayPassword);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/recharge")
    public Result<Void> recharge(@RequestBody Map<String, String> body) {
        Long userId = Long.parseLong(body.get("userId"));
        BigDecimal amount = new BigDecimal(body.get("amount"));
        String payPassword = body.get("payPassword");
        try {
            walletService.recharge(userId, amount, payPassword);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/withdraw")
    public Result<Void> withdraw(@RequestBody Map<String, String> body) {
        Long userId = Long.parseLong(body.get("userId"));
        BigDecimal amount = new BigDecimal(body.get("amount"));
        String payPassword = body.get("payPassword");
        try {
            walletService.withdraw(userId, amount, payPassword);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/logs")
    public Result<PageResult<WalletLog>> logs(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(walletService.getLogs(userId, page, size));
    }
}
