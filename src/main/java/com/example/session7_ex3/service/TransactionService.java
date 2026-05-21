package com.example.session7_ex3.service;

import com.example.session7_ex3.security.RequiresOTP;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    @RequiresOTP(
            otpArgIndex = 1,
            missingMessage = "Rút tiền thất bại: OTP không được để trống",
            invalidMessage = "Rút tiền thất bại: Sai OTP"
    )
    public String withdraw(double amount, String otp) {
        return "Rút tiền thành công";
    }

    @RequiresOTP(
            otpArgIndex = 2,
            missingMessage = "Chuyển khoản thất bại: OTP không được để trống",
            invalidMessage = "Chuyển khoản thất bại: Sai OTP"
    )
    public String transfer(String toUser, double amount, String otp) {
        return "Chuyển khoản thành công";
    }

    public String getBalance(String userId) {
        return "Số dư hiện tại: 10,000,000 VND";
    }
}
