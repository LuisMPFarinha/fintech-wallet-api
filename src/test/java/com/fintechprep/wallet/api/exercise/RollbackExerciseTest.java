package com.fintechprep.wallet.api.exercise;
import com.fintechprep.wallet.api.dto.TransferRequest;
import com.fintechprep.wallet.api.entity.Wallet;
import com.fintechprep.wallet.api.repository.WalletRepository;
import com.fintechprep.wallet.api.repository.TransactionRepository;
import com.fintechprep.wallet.api.service.WalletService;
import com.fintechprep.wallet.api.validation.TransferFailureHook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class RollbackExerciseTest {
    @Autowired
    WalletRepository walletRepository;
    @Autowired
    WalletService walletService;
    @Autowired TransactionRepository transactionRepository;

    @MockitoBean
    TransferFailureHook transferFailureHook;

    @Test
    void failedTransferRollsBackAllChanges() {
        UUID ownerId1 = UUID.randomUUID();
        Wallet wallet1 = walletRepository.save(new Wallet(ownerId1, new BigDecimal("100")));

        UUID ownerId2 = UUID.randomUUID();
        Wallet wallet2 = walletRepository.save(new Wallet(ownerId2, new BigDecimal("100")));

        long transactionCountBefore = transactionRepository.count();

        doThrow(new RuntimeException("boom")).when(transferFailureHook).afterTransactionSaved();
        TransferRequest request = new TransferRequest(wallet1.getId(), wallet2.getId(), new BigDecimal("50"), null);
        assertThatThrownBy(() -> walletService.transfer(request)).isInstanceOf(RuntimeException.class).hasMessage("boom");

        assertThat(walletRepository.findById(wallet1.getId()).orElseThrow().getBalance()).isEqualByComparingTo("100.00");
        assertThat(walletRepository.findById(wallet2.getId()).orElseThrow().getBalance()).isEqualByComparingTo("100.00");
        assertThat(transactionRepository.count()).isEqualTo(transactionCountBefore);
    }
}
