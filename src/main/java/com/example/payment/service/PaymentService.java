
package com.example.payment.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.example.payment.bloomfilter.BloomFilter;
import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.entity.Payment;
import com.example.payment.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BloomFilter bloomFilter;

    public PaymentService(
            PaymentRepository paymentRepository,
            BloomFilter bloomFilter) {

        this.paymentRepository = paymentRepository;
        this.bloomFilter = bloomFilter;
    }

    // Process payment
    public synchronized PaymentResponse processPayment(PaymentRequest request)  {

        String transactionId = request.getTransactionId();

        // Step 1: Check Bloom Filter
        boolean mightExist = bloomFilter.mightContain(transactionId);

        // Step 2: If possibly present, verify in database
        if (mightExist) {

            var existingPayment = paymentRepository.findById(transactionId);

            if (existingPayment.isPresent()) {

                return new PaymentResponse(
                        transactionId,
                        "DUPLICATE",
                        "Transaction already processed",
                        existingPayment.get().getAmount(),
                        existingPayment.get().getCurrency()
                );
            }
        }

        // Step 3: Create payment
        Payment payment = new Payment(
                transactionId,
                request.getAmount(),
                request.getCurrency()
        );

        try {

            // Step 4: Save and flush to detect duplicate IDs immediately
            Payment savedPayment = paymentRepository.saveAndFlush(payment);

            // Step 5: Update Bloom Filter only after successful persistence
            bloomFilter.add(transactionId);

            return new PaymentResponse(
                    savedPayment.getTransactionId(),
                    "SUCCESS",
                    "Payment processed successfully",
                    savedPayment.getAmount(),
                    savedPayment.getCurrency()
            );

        } catch (DataIntegrityViolationException exception) {

            // Database protects against concurrent duplicate requests
            var existingPayment = paymentRepository.findById(transactionId);

            if (existingPayment.isPresent()) {

                Payment existing = existingPayment.get();

                return new PaymentResponse(
                        transactionId,
                        "DUPLICATE",
                        "Transaction already processed",
                        existing.getAmount(),
                        existing.getCurrency()
                );
            }

            throw exception;
        }
    }

    // Retrieve payment details
    public PaymentResponse getPayment(String transactionId) {

        Payment payment = paymentRepository.findById(transactionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment not found: " + transactionId));

        return new PaymentResponse(
                payment.getTransactionId(),
                "SUCCESS",
                "Payment details retrieved successfully",
                payment.getAmount(),
                payment.getCurrency()
        );
    }

    // Check Bloom Filter membership
    public boolean checkBloomFilter(String transactionId) {

        return bloomFilter.mightContain(transactionId);
    }
}
