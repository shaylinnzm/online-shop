package org.example.service;

import org.example.model.Money;

public interface PaymentGateway {
    boolean processPayment(String orderId, Money amount);
}