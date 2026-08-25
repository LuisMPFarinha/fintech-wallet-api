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
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ConcurrencyExerciseTest {
    @Autowired WalletRepository walletRepository;
    @Autowired WalletService walletService;
    @Autowired TransactionRepository transactionRepository;

    @Test
    void concurrentTransfersCannotOverdrawWalletAfterLockingFix() throws Exception {
        UUID ownerId1 = UUID.randomUUID();
        Wallet wallet1 = walletRepository.save(new Wallet(ownerId1, new BigDecimal("100")));

        UUID ownerId2 = UUID.randomUUID();
        Wallet wallet2 = walletRepository.save(new Wallet(ownerId2, new BigDecimal("100")));

        long before = transactionRepository.count();

        TransferRequest request1 = new TransferRequest(wallet1.getId(), wallet2.getId(), new BigDecimal("80"), UUID.randomUUID().toString());
        TransferRequest request2 = new TransferRequest(wallet1.getId(), wallet2.getId(), new BigDecimal("80"), UUID.randomUUID().toString());

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        Future<?> future1 = executor.submit(() -> {
            ready.countDown();
            start.await();
            walletService.transfer(request1);
            return null;
        });

        Future<?> future2 = executor.submit(() -> {
            ready.countDown();
            start.await();
            walletService.transfer(request2);
            return null;
        });

        ready.await();
        start.countDown();

        future1.get();
        future2.get();

        executor.shutdown();

        assertThat(walletRepository.findById(wallet1.getId()).get().getBalance()).isEqualByComparingTo("20.00");
        assertThat(walletRepository.findById(wallet2.getId()).get().getBalance()).isEqualByComparingTo("180.00");
        assertThat(transactionRepository.count()).isEqualTo(before + 1);
    }
}
