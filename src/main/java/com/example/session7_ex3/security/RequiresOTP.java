package com.example.session7_ex3.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresOTP {

    int otpArgIndex();

    String missingMessage() default "Giao dịch thất bại: OTP không được để trống";

    String invalidMessage() default "Giao dịch thất bại: Sai OTP";
}
