package com.fintechprep.wallet.api.exercise;

import com.fintechprep.wallet.api.repository.TransactionRepository;
import com.fintechprep.wallet.api.dto.TransferRequest;
import com.fintechprep.wallet.api.entity.Wallet;
import com.fintechprep.wallet.api.repository.WalletRepository;
import com.fintechprep.wallet.api.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class IdempotencyExerciseTest {
    @Autowired WalletRepository walletRepository;
    @Autowired WalletService walletService;
    @Autowired TransactionRepository transactionRepository;

    @Test
    void duplicateIdempotencyKeyReturnsOriginalResult() {
        UUID ownerId1 = UUID.randomUUID();
        Wallet wallet1 = walletRepository.save(new Wallet(ownerId1, new BigDecimal("100")));

        UUID ownerId2 = UUID.randomUUID();
        Wallet wallet2 = walletRepository.save(new Wallet(ownerId2, new BigDecimal("100")));

        long before = transactionRepository.count();

        String idempotencyKey = UUID.randomUUID().toString();

        TransferRequest request1 = new TransferRequest(wallet1.getId(), wallet2.getId(), new BigDecimal("25"), idempotencyKey);
        walletService.transfer(request1);

        TransferRequest request2 = new TransferRequest(wallet1.getId(), wallet2.getId(), new BigDecimal("20"), idempotencyKey);
        walletService.transfer(request2);

        assertThat(walletRepository.findById(wallet1.getId()).get().getBalance()).isEqualByComparingTo("75.00");
        assertThat(walletRepository.findById(wallet2.getId()).get().getBalance()).isEqualByComparingTo("125.00");
        assertThat(transactionRepository.count()).isEqualTo(before + 1);
    }
}
