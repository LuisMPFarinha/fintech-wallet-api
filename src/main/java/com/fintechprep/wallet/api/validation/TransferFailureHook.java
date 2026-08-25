package com.fintechprep.wallet.api.validation;
import org.springframework.stereotype.Component;

@Component
public class TransferFailureHook {
    public void afterTransactionSaved() {
    }
}
