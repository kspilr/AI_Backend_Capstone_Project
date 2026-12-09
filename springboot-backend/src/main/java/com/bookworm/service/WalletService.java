package com.bookworm.service;

import com.bookworm.dto.WalletDTO;
import com.bookworm.entity.User;
import com.bookworm.repository.GiftPointsTransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class WalletService {

    @Value("${bookworm.gift-point-value:1.0}")
    private double pointValue;

    private final GiftPointsTransactionRepository transactionRepository;

    public WalletService(GiftPointsTransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public WalletDTO.WalletResponse getWalletDetails(User user) {
        List<WalletDTO.WalletTransactionResponse> history = transactionRepository.findByUserIdOrderByTimestampDesc(user.getId())
                .stream()
                .map(tx -> new WalletDTO.WalletTransactionResponse(tx.getId(), tx.getPoints(), tx.getDescription(), tx.getTimestamp()))
                .toList();

        double rupeeValue = user.getGiftPoints() * pointValue;

        return new WalletDTO.WalletResponse(
                user.getId(),
                user.getGiftPoints(),
                rupeeValue,
                history
        );
    }
}
