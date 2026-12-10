
package com.example.payment.controller;

import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Create a payment
    @PostMapping("/payments")
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response =
                paymentService.processPayment(request);

        return ResponseEntity.ok(response);
    }

    // Get payment by transaction ID
    @GetMapping("/payments/{transactionId}")
    public ResponseEntity<?> getPayment(
            @PathVariable String transactionId) {

        return ResponseEntity.ok(
                paymentService.getPayment(transactionId)
        );
    }

    // Check transaction ID in Bloom Filter
    @GetMapping("/bloom-filter/check/{transactionId}")
    public ResponseEntity<Map<String, Object>> checkBloomFilter(
            @PathVariable String transactionId) {

        boolean mightExist =
                paymentService.checkBloomFilter(transactionId);

        return ResponseEntity.ok(Map.of(
                "transactionId", transactionId,
                "mightExist", mightExist,
                "message", mightExist
                        ? "Transaction may exist. Verify in database."
                        : "Transaction definitely does not exist."
        ));
    }
}
