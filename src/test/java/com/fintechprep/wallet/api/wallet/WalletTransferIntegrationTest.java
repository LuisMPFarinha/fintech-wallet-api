package com.fintechprep.wallet.api.wallet;

import com.fintechprep.wallet.api.entity.Wallet;
import com.fintechprep.wallet.api.repository.WalletRepository;
import com.fintechprep.wallet.api.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class WalletTransferIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    WalletRepository walletRepository;

    @Autowired
    TransactionRepository transactionRepository;

    @Test
    void transferEndpointPersistsWalletBalancesAndTransaction() throws Exception {
        UUID fromWalletId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID toWalletId = UUID.fromString("22222222-2222-2222-2222-222222222222");

        mockMvc.perform(post("/api/wallets/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "fromWalletId", fromWalletId,
                                "toWalletId", toWalletId,
                                "amount", "125.00"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(125.00))
                .andExpect(jsonPath("$.fromBalance").value(875.00))
                .andExpect(jsonPath("$.toBalance").value(375.00));

        Wallet from = walletRepository.findById(fromWalletId).orElseThrow();
        Wallet to = walletRepository.findById(toWalletId).orElseThrow();

        assertThat(from.getBalance()).isEqualByComparingTo(new BigDecimal("875.00"));
        assertThat(to.getBalance()).isEqualByComparingTo(new BigDecimal("375.00"));
        assertThat(transactionRepository.count()).isEqualTo(1);
    }
}
