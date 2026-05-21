package com.example.session7_ex3.security;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class OtpSecurityAspect {

    private static final String VALID_OTP = "123456";

    @Around("@annotation(requiresOTP)")
    public Object enforceOtp(ProceedingJoinPoint joinPoint, RequiresOTP requiresOTP) throws Throwable {
        String otp = extractOtp(joinPoint.getArgs(), requiresOTP.otpArgIndex());

        if (otp == null || otp.strip().isEmpty()) {
            return requiresOTP.missingMessage();
        }

        if (!verifyOtp(otp.strip())) {
            return requiresOTP.invalidMessage();
        }

        return joinPoint.proceed();
    }

    private String extractOtp(Object[] args, int otpArgIndex) {
        if (otpArgIndex < 0 || otpArgIndex >= args.length) {
            throw new IllegalArgumentException("otpArgIndex không hợp lệ cho phương thức được đánh dấu @RequiresOTP");
        }

        Object otpValue = args[otpArgIndex];
        if (otpValue == null) {
            return null;
        }

        if (!(otpValue instanceof String otp)) {
            throw new IllegalArgumentException("Tham số OTP phải có kiểu String");
        }

        return otp;
    }

    private boolean verifyOtp(String otp) {
        return VALID_OTP.equals(otp);
    }
}
