
package com.example.payment.service;

import com.example.payment.bloomfilter.BloomFilter;
import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.entity.Payment;
import com.example.payment.repository.PaymentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    private PaymentRepository paymentRepository;
    private BloomFilter bloomFilter;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentRepository = mock(PaymentRepository.class);
        bloomFilter = new BloomFilter(1000, 3);

        paymentService = new PaymentService(
                paymentRepository,
                bloomFilter
        );
    }

    @Test
    void shouldProcessNewPaymentSuccessfully() {

        PaymentRequest request = new PaymentRequest();
        request.setTransactionId("TXN1001");
        request.setAmount(new BigDecimal("1500.00"));
        request.setCurrency("INR");

        when(paymentRepository.saveAndFlush(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response =
                paymentService.processPayment(request);

        assertEquals("SUCCESS", response.getStatus());
        assertTrue(bloomFilter.mightContain("TXN1001"));

        verify(paymentRepository, times(1))
                .saveAndFlush(any(Payment.class));
    }

    @Test
    void shouldRejectDuplicatePayment() {

        String transactionId = "TXN1001";

        Payment existingPayment = mock(Payment.class);

        bloomFilter.add(transactionId);

        when(paymentRepository.findById(transactionId))
                .thenReturn(Optional.of(existingPayment));

        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(transactionId);
        request.setAmount(new BigDecimal("1500.00"));
        request.setCurrency("INR");

        PaymentResponse response =
                paymentService.processPayment(request);

        assertEquals("DUPLICATE", response.getStatus());

        verify(paymentRepository, never())
                .saveAndFlush(any(Payment.class));
    }

    @Test
    void shouldHandleConcurrentDuplicateRequests() throws Exception {

        String transactionId = "TXN-CONCURRENT-1";

        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(transactionId);
        request.setAmount(new BigDecimal("2000.00"));
        request.setCurrency("INR");

        AtomicInteger saveCount = new AtomicInteger(0);
        AtomicReference<Payment> savedPayment =
                new AtomicReference<>();

        when(paymentRepository.findById(transactionId))
                .thenAnswer(invocation ->
                        Optional.ofNullable(savedPayment.get())
                );

        when(paymentRepository.saveAndFlush(any(Payment.class)))
                .thenAnswer(invocation -> {

                    Payment payment = invocation.getArgument(0);

                    saveCount.incrementAndGet();

                    Thread.sleep(100);

                    savedPayment.set(payment);

                    return payment;
                });

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch startSignal = new CountDownLatch(1);

        try {
            Callable<PaymentResponse> task = () -> {
                startSignal.await();
                return paymentService.processPayment(request);
            };

            Future<PaymentResponse> first =
                    executor.submit(task);

            Future<PaymentResponse> second =
                    executor.submit(task);

            startSignal.countDown();

            PaymentResponse response1 = first.get();
            PaymentResponse response2 = second.get();

            assertEquals(1, saveCount.get());

            assertTrue(
                    response1.getStatus().equals("SUCCESS")
                    || response2.getStatus().equals("SUCCESS")
            );

            assertTrue(
                    response1.getStatus().equals("DUPLICATE")
                    || response2.getStatus().equals("DUPLICATE")
            );

        } finally {
            executor.shutdownNow();
        }
    }
}
