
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
            .ignoringFields("id", "number")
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
            .ignoringFields("number")
            .isEqualTo(TransactionTypes.valid());
    }

}
