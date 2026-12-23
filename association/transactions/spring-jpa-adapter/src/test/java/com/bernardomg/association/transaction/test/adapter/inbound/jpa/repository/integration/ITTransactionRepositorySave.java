
package com.bernardomg.association.transaction.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.transaction.TestApplication;
import com.bernardomg.association.transaction.adapter.inbound.jpa.model.TransactionEntity;
import com.bernardomg.association.transaction.adapter.inbound.jpa.model.TransactionTypeEntity;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.TransactionSpringRepository;
import com.bernardomg.association.transaction.domain.model.Transaction;
import com.bernardomg.association.transaction.domain.repository.TransactionRepository;
import com.bernardomg.association.transaction.test.configuration.data.annotation.PositiveTransaction;
import com.bernardomg.association.transaction.test.configuration.data.annotation.TransactionWithType;
import com.bernardomg.association.transaction.test.configuration.data.annotation.ValidTransactionType;
import com.bernardomg.association.transaction.test.configuration.factory.TransactionTypeConstants;
import com.bernardomg.association.transaction.test.configuration.factory.Transactions;
import com.bernardomg.association.transaction.test.factory.TransactionEntities;
import com.bernardomg.test.annotation.IntegrationTest;
import com.bernardomg.test.configuration.argument.DecimalArgumentsProvider;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("TransactionRepository - save")
class ITTransactionRepositorySave {

    @Autowired
    private TransactionRepository       repository;

    @Autowired
    private TransactionSpringRepository springRepository;

    @Test
    @ValidTransactionType
    @DisplayName("When saving a transaction with type, then the type is persisted")
    void testSave_AssignsType_Persisted() {
        final List<TransactionEntity> transactions;

        // WHEN
        repository.save(Transactions.withType());

        // THEN
        transactions = springRepository.findAll();

        Assertions.assertThat(transactions)
            .as("When saving a transaction with type, then the type is persisted")
            .hasSize(1)
            .first()
            .extracting(TransactionEntity::getTransactionType)
            .as("When saving a transaction with type, then the type is persisted")
            .extracting(TransactionTypeEntity::getNumber)
            .as("When saving a transaction with type, then the type is persisted")
            .isEqualTo(TransactionTypeConstants.NUMBER);
    }

    @Test
    @ValidTransactionType
    @DisplayName("When saving a transaction with type, then the type is returned")
    void testSave_AssignsType_Returned() {
        final Transaction transaction;
        final Transaction created;

        // GIVEN
        transaction = Transactions.withType();

        // WHEN
        created = repository.save(transaction);

        // THEN
        Assertions.assertThat(created.transactionType())
            .as("When saving a transaction with type, then the type is returned")
            .contains(TransactionTypeConstants.NUMBER);
    }

    @ParameterizedTest(name = "Amount: {0}")
    @ArgumentsSource(DecimalArgumentsProvider.class)
    @DisplayName("When saving a transaction with a decimal value, then it is persisted")
    void testSave_Decimal_PersistedData(final Float amount) {
        final Transaction       transaction;
        final TransactionEntity entity;

        // GIVEN
        transaction = Transactions.amount(amount);

        // WHEN
        repository.save(transaction);

        // THEN
        entity = springRepository.findAll()
            .iterator()
            .next();

        Assertions.assertThat(entity.getAmount())
            .as("When saving a transaction with a decimal value, then it is persisted")
            .isEqualTo(amount);
    }

    @ParameterizedTest(name = "Amount: {0}")
    @ArgumentsSource(DecimalArgumentsProvider.class)
    @DisplayName("When a transaction with a decimal value is saved, then it is returned")
    void testSave_Decimal_ReturnedData(final Float amount) {
        final Transaction transactionRequest;
        final Transaction transaction;

        // GIVEN
        transactionRequest = Transactions.amount(amount);

        // WHEN
        transaction = repository.save(transactionRequest);

        // THEN
        Assertions.assertThat(transaction.amount())
            .as("When a transaction with a decimal value is saved, then it is returned")
            .isEqualTo(amount);
    }

    @Test
    @DisplayName("When the transaction value is changed, then it is updated")
    @PositiveTransaction
    void testSave_Existing_ChangeValue_PersistedData() {
        final Iterable<TransactionEntity> transactions;
        final Transaction                 transaction;

        // GIVEN
        transaction = Transactions.decimal();

        // WHEN
        repository.save(transaction);

        // THEN
        transactions = springRepository.findAll();

        Assertions.assertThat(transactions)
            .as("When the transaction value is changed, then it is updated")
            .usingRecursiveFieldByFieldElementComparatorIgnoringFields("id", "audit")
            .containsExactly(TransactionEntities.decimal());
    }

    @Test
    @DisplayName("When the transaction value is changed, then it is returned")
    @PositiveTransaction
    void testSave_Existing_ChangeValue_ReturnedData() {
        final Transaction created;
        final Transaction transaction;

        // GIVEN
        transaction = Transactions.positive();

        // WHEN
        created = repository.save(transaction);

        // THEN
        Assertions.assertThat(created)
            .as("When the transaction value is changed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Transactions.positive());
    }

    @Test
    @ValidTransactionType
    @TransactionWithType
    @DisplayName("When saving a transaction removing the type, then it is removed")
    void testSave_Existing_ClearsType() {
        final List<TransactionEntity> transactions;

        // WHEN
        repository.save(Transactions.positive());

        // THEN
        transactions = springRepository.findAll();

        Assertions.assertThat(transactions)
            .as("When saving a transaction removing the type, then it is removed")
            .hasSize(1)
            .first()
            .extracting(TransactionEntity::getTransactionType)
            .as("When saving a transaction removing the type, then it is removed")
            .isNull();
    }

    @Test
    @DisplayName("When updating, then the original creation timestamp is preserved in the database")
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
            .as("When updating, then the original creation timestamp is preserved in the database")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When updating, then the original creation timestamp is returned")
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
            .as("When updating, then the original creation timestamp is returned")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When valid data is saved, then the data is persisted")
    void testSave_PersistedData() {
        final Iterable<TransactionEntity> transactions;
        final Transaction                 transaction;

        // GIVEN
        transaction = Transactions.positive();

        // WHEN
        repository.save(transaction);

        // THEN
        transactions = springRepository.findAll();

        Assertions.assertThat(transactions)
            .as("When valid data is saved, then the data is persisted")
            .usingRecursiveFieldByFieldElementComparatorIgnoringFields("id", "index", "audit")
            .containsExactly(TransactionEntities.valid());
    }

    @Test
    @DisplayName("When the component is queried, then the created data is returned")
    void testSave_ReturnedData() {
        final Transaction created;
        final Transaction transaction;

        // GIVEN
        transaction = Transactions.positive();

        // WHEN
        created = repository.save(transaction);

        // THEN
        Assertions.assertThat(created)
            .as("When the component is queried, then the created data is returned")
            .usingRecursiveComparison()
            .ignoringFields("index", "audit")
            .isEqualTo(Transactions.positive());
    }

}
