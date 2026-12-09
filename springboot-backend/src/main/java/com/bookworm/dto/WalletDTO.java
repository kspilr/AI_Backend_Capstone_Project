package com.bookworm.dto;

import java.time.LocalDateTime;
import java.util.List;

public class WalletDTO {

    public record WalletTransactionResponse(
            Long id,
            Integer points,
            String description,
            LocalDateTime timestamp
    ) {}

    public record WalletResponse(
            Long userId,
            Integer currentBalance,
            Double rupeeValue,
            List<WalletTransactionResponse> history
    ) {}
}
