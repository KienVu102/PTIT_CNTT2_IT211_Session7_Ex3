package com.example.session7_ex3.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class TransactionServiceOtpAspectTest {

    @Autowired
    private TransactionService transactionService;

    @Test
    void withdraw_shouldSucceed_whenOtpValid() {
        String result = transactionService.withdraw(100_000, "123456");
        assertEquals("Rút tiền thành công", result);
    }

    @Test
    void withdraw_shouldFail_whenOtpNull() {
        String result = transactionService.withdraw(100_000, null);
        assertEquals("Rút tiền thất bại: OTP không được để trống", result);
    }

    @Test
    void transfer_shouldFail_whenOtpBlank() {
        String result = transactionService.transfer("user_b", 200_000, "   ");
        assertEquals("Chuyển khoản thất bại: OTP không được để trống", result);
    }

    @Test
    void transfer_shouldFail_whenOtpInvalid() {
        String result = transactionService.transfer("user_b", 200_000, "654321");
        assertEquals("Chuyển khoản thất bại: Sai OTP", result);
    }

    @Test
    void getBalance_shouldNotRequireOtp() {
        String result = transactionService.getBalance("user_a");
        assertEquals("Số dư hiện tại: 10,000,000 VND", result);
    }
}
