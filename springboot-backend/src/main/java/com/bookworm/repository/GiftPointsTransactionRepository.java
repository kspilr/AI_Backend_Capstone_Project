package com.bookworm.repository;

import com.bookworm.entity.GiftPointsTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GiftPointsTransactionRepository extends JpaRepository<GiftPointsTransaction, Long> {
    List<GiftPointsTransaction> findByUserIdOrderByTimestampDesc(Long userId);
}
