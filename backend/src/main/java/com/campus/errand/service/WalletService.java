package com.campus.errand.service;

import com.campus.errand.common.PageResult;
import com.campus.errand.entity.Order;
import com.campus.errand.entity.SysUser;
import com.campus.errand.entity.UserWallet;
import com.campus.errand.entity.WalletLog;
import com.campus.errand.mapper.OrderMapper;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.mapper.TaskMapper;
import com.campus.errand.mapper.WalletMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class WalletService {

    @Resource
    private WalletMapper walletMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private TaskMapper taskMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    public UserWallet getWallet(Long userId) {
        UserWallet wallet = walletMapper.selectByUserId(userId);
        if (wallet == null) {
            wallet = new UserWallet();
            wallet.setUserId(userId);
            wallet.setBalance(BigDecimal.ZERO);
            walletMapper.insertWallet(wallet);
        }
        return wallet;
    }

    public void setPayPassword(Long userId, String payPassword, String oldPayPassword) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        if (user.getPayPassword() != null && !user.getPayPassword().isEmpty()) {
            if (oldPayPassword == null || !passwordEncoder.matches(oldPayPassword, user.getPayPassword())) {
                throw new RuntimeException("原支付密码错误");
            }
        }
        String encoded = passwordEncoder.encode(payPassword);
        sysUserMapper.updatePayPassword(userId, encoded);
    }

    public boolean hasPayPassword(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        return user != null && user.getPayPassword() != null && !user.getPayPassword().isEmpty();
    }

    private void verifyPayPassword(Long userId, String payPassword) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        if (user.getPayPassword() == null || user.getPayPassword().isEmpty()) {
            throw new RuntimeException("请先设置支付密码");
        }
        if (!passwordEncoder.matches(payPassword, user.getPayPassword())) {
            throw new RuntimeException("支付密码错误");
        }
    }

    @Transactional
    public void recharge(Long userId, BigDecimal amount, String payPassword) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new RuntimeException("充值金额必须大于0");
        verifyPayPassword(userId, payPassword);
        UserWallet wallet = getWallet(userId);
        BigDecimal newBalance = wallet.getBalance().add(amount);
        walletMapper.updateBalance(userId, newBalance);
        WalletLog log = new WalletLog();
        log.setUserId(userId);
        log.setType(1);
        log.setAmount(amount);
        log.setBalanceAfter(newBalance);
        log.setDescription("账户充值");
        walletMapper.insertLog(log);
    }

    @Transactional
    public void withdraw(Long userId, BigDecimal amount, String payPassword) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new RuntimeException("提现金额必须大于0");
        verifyPayPassword(userId, payPassword);
        UserWallet wallet = getWallet(userId);
        if (wallet.getBalance().compareTo(amount) < 0) throw new RuntimeException("余额不足");
        BigDecimal newBalance = wallet.getBalance().subtract(amount);
        walletMapper.updateBalance(userId, newBalance);
        WalletLog log = new WalletLog();
        log.setUserId(userId);
        log.setType(2);
        log.setAmount(amount);
        log.setBalanceAfter(newBalance);
        log.setDescription("余额提现");
        walletMapper.insertLog(log);
    }

    @Transactional
    public void payForTask(Long userId, BigDecimal amount, String payPassword) {
        verifyPayPassword(userId, payPassword);
        UserWallet wallet = getWallet(userId);
        if (wallet.getBalance().compareTo(amount) < 0) throw new RuntimeException("余额不足，请先充值");
        BigDecimal newBalance = wallet.getBalance().subtract(amount);
        walletMapper.updateBalance(userId, newBalance);
        WalletLog log = new WalletLog();
        log.setUserId(userId);
        log.setType(3);
        log.setAmount(amount);
        log.setBalanceAfter(newBalance);
        log.setDescription("发布任务支付");
        walletMapper.insertLog(log);
    }

    @Transactional
    public void addIncome(Long accepterId, BigDecimal amount, String orderNo) {
        UserWallet wallet = getWallet(accepterId);
        BigDecimal newBalance = wallet.getBalance().add(amount);
        walletMapper.updateBalance(accepterId, newBalance);
        WalletLog log = new WalletLog();
        log.setUserId(accepterId);
        log.setType(4);
        log.setAmount(amount);
        log.setBalanceAfter(newBalance);
        log.setDescription("订单收入 " + orderNo);
        walletMapper.insertLog(log);
    }

    @Transactional
    public void refund(Long userId, BigDecimal amount, String orderNo) {
        UserWallet wallet = getWallet(userId);
        BigDecimal newBalance = wallet.getBalance().add(amount);
        walletMapper.updateBalance(userId, newBalance);
        WalletLog log = new WalletLog();
        log.setUserId(userId);
        log.setType(5);
        log.setAmount(amount);
        log.setBalanceAfter(newBalance);
        log.setDescription("订单退款 " + orderNo);
        walletMapper.insertLog(log);
    }

    public PageResult<WalletLog> getLogs(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<WalletLog> list = walletMapper.selectLogList(userId, offset, size);
        long total = walletMapper.countLogList(userId);
        return new PageResult<>(list, total);
    }
}
