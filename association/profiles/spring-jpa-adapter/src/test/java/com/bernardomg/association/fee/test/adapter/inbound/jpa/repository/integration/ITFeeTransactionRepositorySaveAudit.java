
package com.bernardomg.association.fee.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.adapter.inbound.jpa.repository.FeeTransactionSpringRepository;
import com.bernardomg.association.fee.domain.model.FeeTransaction;
import com.bernardomg.association.fee.domain.repository.FeeTransactionRepository;
import com.bernardomg.association.fee.test.configuration.factory.Transactions;
import com.bernardomg.association.transaction.test.configuration.data.annotation.PositiveTransaction;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaFeeTransactionRepository - save")
class ITFeeTransactionRepositorySaveAudit {

    @Autowired
    private FeeTransactionRepository       repository;

    @Autowired
    private FeeTransactionSpringRepository springRepository;

    @Test
    @DisplayName("When a fee transaction is created, then the creation timestamp is recorded")
    void testSave_Created_CreationAudit_PersistedData() {
        final FeeTransaction transaction;

        // GIVEN
        transaction = Transactions.positive();

        // WHEN
        repository.save(transaction);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The creation timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isNotNull();
    }

    @Test
    @DisplayName("When a fee transaction is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final FeeTransaction transaction;

        // GIVEN
        transaction = Transactions.positive();

        // WHEN
        repository.save(transaction);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new fee transaction has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the fee transaction amount changes, then the original creation timestamp is preserved")
    @PositiveTransaction
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final FeeTransaction transaction;
        final Instant        createdAt;

        // GIVEN
        transaction = Transactions.decimal();
        createdAt = Objects.requireNonNull(springRepository.findByIndex(transaction.index())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(transaction);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the fee transaction amount changes, then the update timestamp is recorded")
    @PositiveTransaction
    void testSave_Existing_UpdateAudit() {
        final FeeTransaction transaction;

        // GIVEN
        transaction = Transactions.decimal();

        // WHEN
        repository.save(transaction);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
