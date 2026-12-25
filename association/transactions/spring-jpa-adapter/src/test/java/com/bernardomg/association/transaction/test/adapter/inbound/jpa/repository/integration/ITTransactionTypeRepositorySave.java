
package com.bernardomg.association.transaction.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.transaction.TestApplication;
import com.bernardomg.association.transaction.adapter.inbound.jpa.model.TransactionTypeEntity;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.TransactionTypeSpringRepository;
import com.bernardomg.association.transaction.domain.model.TransactionType;
import com.bernardomg.association.transaction.domain.repository.TransactionTypeRepository;
import com.bernardomg.association.transaction.test.configuration.data.annotation.ValidTransactionType;
import com.bernardomg.association.transaction.test.configuration.factory.TransactionTypes;
import com.bernardomg.association.transaction.test.factory.TransactionTypeEntities;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("TransactionTypeRepository - save")
class ITTransactionTypeRepositorySave {

    @Autowired
    private TransactionTypeRepository       repository;

    @Autowired
    private TransactionTypeSpringRepository springRepository;

    @Test
    @DisplayName("When a type is created and updated, then audit timestamps are recorded and creation metadata is retained")
    void testSave_Audit() {
        final TransactionType created;
        final TransactionType updated;
        final TransactionType read;

        // GIVEN
        created = repository.findOne(repository.save(new TransactionType(-1, "Audit original", "#123456"))
            .number())
            .orElseThrow();

        // WHEN
        updated = repository.save(new TransactionType(created.number(), "Audit changed", "#654321"));
        read = repository.findOne(created.number())
            .orElseThrow();

        // THEN
        Assertions.assertThat(created.audit()
            .createdAt())
            .isNotNull();
        Assertions.assertThat(updated.audit()
            .createdAt())
            .isEqualTo(created.audit()
                .createdAt());
        Assertions.assertThat(updated.audit()
            .createdBy())
            .isEqualTo(created.audit()
                .createdBy());
        Assertions.assertThat(updated.audit()
            .updatedAt())
            .isNotNull();
        Assertions.assertThat(updated.audit()
            .updatedAt())
            .isAfterOrEqualTo(created.audit()
                .createdAt());
        Assertions.assertThat(read.audit()
            .createdAt())
            .isEqualTo(created.audit()
                .createdAt());
        Assertions.assertThat(read.audit()
            .createdBy())
            .isEqualTo(created.audit()
                .createdBy());
        Assertions.assertThat(read.audit()
            .updatedAt())
            .isNotNull();
        Assertions.assertThat(read.audit()
            .updatedAt())
            .isAfterOrEqualTo(created.audit()
                .createdAt());
        Assertions.assertThat(read.description())
            .isEqualTo("Audit changed");
    }

    @Test
    @DisplayName("When the transaction value is changed, then it is updated")
    @ValidTransactionType
    void testSave_Existing_ChangeValue_PersistedData() {
        final Iterable<TransactionTypeEntity> transactionTypes;
        final TransactionType                 transactionType;

        // GIVEN
        transactionType = TransactionTypes.valid();

        // WHEN
        repository.save(transactionType);

        // THEN
        transactionTypes = springRepository.findAll();

        Assertions.assertThat(transactionTypes)
            .as("The updated transaction type is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(TransactionTypeEntities.valid());
    }

    @Test
    @DisplayName("When the transaction value is changed, then it is returned")
    @ValidTransactionType
    void testSave_Existing_ChangeValue_ReturnedData() {
        final TransactionType created;
        final TransactionType transactionType;

        // GIVEN
        transactionType = TransactionTypes.valid();

        // WHEN
        created = repository.save(transactionType);

        // THEN
        Assertions.assertThat(created)
            .as("When the transaction value is changed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(TransactionTypes.valid());
    }

    @Test
    @DisplayName("When valid data is saved, then the data is persisted")
    void testSave_PersistedData() {
        final Iterable<TransactionTypeEntity> transactionTypes;
        final TransactionType                 transactionType;

        // GIVEN
        transactionType = TransactionTypes.valid();

        // WHEN
        repository.save(transactionType);

        // THEN
        transactionTypes = springRepository.findAll();

        Assertions.assertThat(transactionTypes)
            .as("The transaction type is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number", "audit")
            .isEqualTo(TransactionTypeEntities.valid());
    }

    @Test
    @DisplayName("When the component is queried, then the created data is returned")
    void testSave_ReturnedData() {
        final TransactionType created;
        final TransactionType transactionType;

        // GIVEN
        transactionType = TransactionTypes.valid();

        // WHEN
        created = repository.save(transactionType);

        // THEN
        Assertions.assertThat(created)
            .as("When the component is queried, then the created data is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(TransactionTypes.valid());
    }

}
