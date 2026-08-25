package com.fintechprep.wallet.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferResponse(
        UUID transactionId,
        UUID fromWalletId,
        UUID toWalletId,
        BigDecimal amount,
        BigDecimal fromBalance,
        BigDecimal toBalance,
        Instant createdAt
) {
}
