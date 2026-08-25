package com.fintechprep.wallet.api.exercise;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Disabled("Exercise: add ownership authorization and prove logs do not expose sensitive request data.")
class SecurityAndLoggingExerciseTest {

    @Test
    void ownerCannotTransferFromAnotherUsersWallet() {
        assertThat(false).as("TODO: model the authenticated user and enforce wallet ownership").isTrue();
    }

    @Test
    void logsDoNotContainRawIdempotencyKeysOrSensitiveIdentifiers() {
        assertThat(false).as("TODO: capture logs and assert sensitive values are redacted or absent").isTrue();
    }
}
