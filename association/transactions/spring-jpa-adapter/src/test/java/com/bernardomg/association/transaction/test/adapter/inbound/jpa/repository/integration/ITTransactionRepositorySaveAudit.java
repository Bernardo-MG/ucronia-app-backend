
package com.bernardomg.association.transaction.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.transaction.TestApplication;
import com.bernardomg.association.transaction.adapter.inbound.jpa.model.TransactionEntity;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.TransactionSpringRepository;
import com.bernardomg.association.transaction.domain.model.Transaction;
import com.bernardomg.association.transaction.domain.repository.TransactionRepository;
import com.bernardomg.association.transaction.test.configuration.data.annotation.PositiveTransaction;
import com.bernardomg.association.transaction.test.configuration.factory.Transactions;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaTransactionRepository - save")
class ITTransactionRepositorySaveAudit {

    @Autowired
    private TransactionRepository       repository;

    @Autowired
    private TransactionSpringRepository springRepository;

    @Test
    @DisplayName("When a transaction is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final Transaction transaction;
        final Transaction saved;

        // GIVEN
        transaction = Transactions.positive();

        // WHEN
        saved = repository.save(transaction);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a transaction is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final Transaction transaction;

        // GIVEN
        transaction = Transactions.positive();

        // WHEN
        repository.save(transaction);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new transaction has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the transaction amount changes, then the original creation timestamp is preserved in the database")
    @PositiveTransaction
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Transaction             transaction;
        final TransactionEntity       existing;
        final Instant                 createdAt;
        final List<TransactionEntity> transactions;

        // GIVEN
        transaction = Transactions.decimal();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(transaction);

        // THEN
        transactions = springRepository.findAll();

        Assertions.assertThat(transactions)
            .as("When the transaction amount changes, then the original creation timestamp is preserved in the database")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the transaction amount changes, then the original creation timestamp is returned")
    @PositiveTransaction
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Transaction       transaction;
        final TransactionEntity existing;
        final Instant           createdAt;
        final Transaction       saved;

        // GIVEN
        transaction = Transactions.decimal();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(transaction);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("When the transaction amount changes, then the original creation timestamp is returned")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the transaction amount changes, then the update timestamp is recorded")
    @PositiveTransaction
    void testSave_Existing_UpdateAudit() {
        final Transaction transaction;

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
