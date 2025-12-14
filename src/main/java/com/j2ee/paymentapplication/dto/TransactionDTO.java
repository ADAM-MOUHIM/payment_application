package com.j2ee.paymentapplication.dto;

import java.time.LocalDateTime;

public record TransactionDTO(
        String recipientEmail,
        Double amount,
        LocalDateTime date
) {}
