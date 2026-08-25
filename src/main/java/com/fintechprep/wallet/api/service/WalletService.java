package com.fintechprep.wallet.api.service;

import com.fintechprep.wallet.api.entity.Wallet;
import com.fintechprep.wallet.api.repository.WalletRepository;
import com.fintechprep.wallet.api.repository.TransactionRepository;
import com.fintechprep.wallet.api.entity.WalletTransaction;
import com.fintechprep.wallet.api.validation.TransferFailureHook;
import com.fintechprep.wallet.api.dto.TransferRequest;
import com.fintechprep.wallet.api.dto.TransferResponse;
import com.fintechprep.wallet.api.validation.WalletNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class WalletService {
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final TransferFailureHook transferFailureHook;

    public WalletService(WalletRepository walletRepository, TransactionRepository transactionRepository, TransferFailureHook transferFailureHook) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.transferFailureHook = transferFailureHook;
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        Optional<WalletTransaction> previousTransfer = transactionRepository.findByIdempotencyKey(request.idempotencyKey());
        if(previousTransfer.isPresent()) {
            WalletTransaction result = previousTransfer.get();

            Wallet from = walletRepository.findById(result.getFromWalletId())
                    .orElseThrow(() -> new WalletNotFoundException(result.getFromWalletId()));
            Wallet to = walletRepository.findById(result.getToWalletId())
                    .orElseThrow(() -> new WalletNotFoundException(result.getToWalletId()));

            return createTransferResponse(result, from, to);
        }

        if (request.fromWalletId().equals(request.toWalletId())) {
            throw new IllegalArgumentException("Cannot transfer to the same wallet");
        }

        Wallet from = walletRepository.findById(request.fromWalletId())
                .orElseThrow(() -> new WalletNotFoundException(request.fromWalletId()));
        Wallet to = walletRepository.findById(request.toWalletId())
                .orElseThrow(() -> new WalletNotFoundException(request.toWalletId()));

        from.debit(request.amount());
        to.credit(request.amount());

        WalletTransaction transaction = transactionRepository.save(
                new WalletTransaction(from.getId(), to.getId(), request.amount(), request.idempotencyKey())
        );

        transferFailureHook.afterTransactionSaved();

        return createTransferResponse(transaction, from, to);
    }

    private TransferResponse createTransferResponse(WalletTransaction result, Wallet from, Wallet to) {
        return new TransferResponse(
                result.getId(),
                result.getFromWalletId(),
                result.getToWalletId(),
                result.getAmount(),
                from.getBalance(),
                to.getBalance(),
                result.getCreatedAt()
        );
    }
}
