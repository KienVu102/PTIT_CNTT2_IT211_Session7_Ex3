package com.example.session7_ex3.controller;

import com.example.session7_ex3.service.TransactionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/withdraw")
    public ApiResponse withdraw(@RequestBody WithdrawRequest request) {
        String message = transactionService.withdraw(request.amount(), request.otp());
        return new ApiResponse(message);
    }

    @PostMapping("/transfer")
    public ApiResponse transfer(@RequestBody TransferRequest request) {
        String message = transactionService.transfer(request.toUser(), request.amount(), request.otp());
        return new ApiResponse(message);
    }

    @GetMapping("/balance")
    public ApiResponse getBalance(@RequestParam String userId) {
        String message = transactionService.getBalance(userId);
        return new ApiResponse(message);
    }

    public record WithdrawRequest(double amount, String otp) {
    }

    public record TransferRequest(String toUser, double amount, String otp) {
    }

    public record ApiResponse(String message) {
    }
}
