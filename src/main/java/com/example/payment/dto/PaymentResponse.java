
package com.example.payment.dto;

import java.math.BigDecimal;

public class PaymentResponse {

    private String transactionId;
    private String status;
    private String message;
    private BigDecimal amount;
    private String currency;

    public PaymentResponse() {
    }

    public PaymentResponse(
            String transactionId,
            String status,
            String message,
            BigDecimal amount,
            String currency) {

        this.transactionId = transactionId;
        this.status = status;
        this.message = message;
        this.amount = amount;
        this.currency = currency;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
