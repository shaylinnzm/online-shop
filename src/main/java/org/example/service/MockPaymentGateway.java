package org.example.service;

import org.example.model.Money;

public class MockPaymentGateway implements PaymentGateway {
    @Override
    public boolean processPayment(String orderId, Money amount) {
        return amount != null && amount.amount().signum() > 0;
    }
}