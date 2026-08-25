package com.fintechprep.wallet.api.exercise;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Disabled("Exercise: add paginated history, keyset pagination, async post-transfer events, and safe retry simulation.")
class HistoryPaginationAndAsyncExerciseTest {

    @Test
    void transactionHistoryUsesStableKeysetPagination() {
        assertThat(false).as("TODO: expose transaction history ordered by createdAt/id with cursor pagination").isTrue();
    }

    @Test
    void transferPublishesEventOnlyAfterCommit() {
        assertThat(false).as("TODO: use TransactionSynchronization or @TransactionalEventListener(AFTER_COMMIT)").isTrue();
    }

    @Test
    void transientFailureCanBeRetriedWithoutDoubleCharging() {
        assertThat(false).as("TODO: combine retry behavior with idempotency and transaction boundaries").isTrue();
    }
}
