package com.fintechprep.wallet.api.wallet;

import com.fintechprep.wallet.api.dto.TransferRequest;
import com.fintechprep.wallet.api.dto.TransferResponse;
import com.fintechprep.wallet.api.entity.Wallet;
import com.fintechprep.wallet.api.repository.WalletRepository;
import com.fintechprep.wallet.api.repository.TransactionRepository;
import com.fintechprep.wallet.api.service.WalletService;
import com.fintechprep.wallet.api.entity.WalletTransaction;
import com.fintechprep.wallet.api.validation.InsufficientFundsException;
import com.fintechprep.wallet.api.validation.TransferFailureHook;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WalletServiceTest {

    private final WalletRepository walletRepository = mock(WalletRepository.class);
    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final TransferFailureHook transferFailureHook = mock(TransferFailureHook.class);
    private final WalletService walletService = new WalletService(walletRepository, transactionRepository, transferFailureHook);

    @Test
    void transferMovesMoneyAndSavesTransaction() {
        UUID fromWalletId = UUID.randomUUID();
        UUID toWalletId = UUID.randomUUID();
        Wallet from = wallet(fromWalletId, "100.00");
        Wallet to = wallet(toWalletId, "25.00");

        when(walletRepository.findById(fromWalletId)).thenReturn(Optional.of(from));
        when(walletRepository.findById(toWalletId)).thenReturn(Optional.of(to));
        when(transactionRepository.save(any(WalletTransaction.class))).thenAnswer(invocation -> {
            WalletTransaction transaction = invocation.getArgument(0);
            ReflectionTestUtils.setField(transaction, "id", UUID.randomUUID());
            ReflectionTestUtils.setField(transaction, "createdAt", Instant.parse("2026-01-01T00:00:00Z"));
            return transaction;
        });

        TransferResponse response = walletService.transfer(new TransferRequest(
                fromWalletId,
                toWalletId,
                new BigDecimal("40.00"),
                null
        ));

        assertThat(response.fromBalance()).isEqualByComparingTo("60.00");
        assertThat(response.toBalance()).isEqualByComparingTo("65.00");
        assertThat(response.amount()).isEqualByComparingTo("40.00");
        assertThat(response.transactionId()).isNotNull();
        verify(transactionRepository).save(any(WalletTransaction.class));
    }

    @Test
    void transferRejectsInsufficientFunds() {
        UUID fromWalletId = UUID.randomUUID();
        UUID toWalletId = UUID.randomUUID();

        when(walletRepository.findById(fromWalletId)).thenReturn(Optional.of(wallet(fromWalletId, "10.00")));
        when(walletRepository.findById(toWalletId)).thenReturn(Optional.of(wallet(toWalletId, "25.00")));

        assertThatThrownBy(() -> walletService.transfer(new TransferRequest(
                fromWalletId,
                toWalletId,
                new BigDecimal("40.00"),
                null
        ))).isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void transferRejectsSameWallet() {
        UUID walletId = UUID.randomUUID();

        assertThatThrownBy(() -> walletService.transfer(new TransferRequest(
                walletId,
                walletId,
                new BigDecimal("1.00"),
                null
        ))).isInstanceOf(IllegalArgumentException.class);
    }

    private Wallet wallet(UUID id, String balance) {
        Wallet wallet = new Wallet(UUID.randomUUID(), new BigDecimal(balance));
        ReflectionTestUtils.setField(wallet, "id", id);
        return wallet;
    }
}
