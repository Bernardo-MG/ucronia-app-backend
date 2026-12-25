
package com.bernardomg.association.fee.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.adapter.inbound.jpa.model.FeeTypeEntity;
import com.bernardomg.association.fee.adapter.inbound.jpa.repository.FeeTypeSpringRepository;
import com.bernardomg.association.fee.domain.model.FeeType;
import com.bernardomg.association.fee.domain.repository.FeeTypeRepository;
import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.fee.test.configuration.factory.FeeTypeEntities;
import com.bernardomg.association.fee.test.configuration.factory.FeeTypes;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMember;
import com.bernardomg.association.transaction.test.configuration.data.annotation.FeeTransaction;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("FeeTypeRepository - save")
class ITFeeTypeRepositorySave {

    @Autowired
    private FeeTypeRepository       repository;

    @Autowired
    private FeeTypeSpringRepository springRepository;

    @Test
    @DisplayName("When changing a fee type name, then it is persisted")
    @PositiveFeeType
    void testSave_ChangeName_PersistedData() {
        final Iterable<FeeTypeEntity> feeTypes;
        final FeeType                 feeType;

        // GIVEN
        feeType = FeeTypes.nameChange();

        // WHEN
        repository.save(feeType);

        // THEN
        feeTypes = springRepository.findAll();

        // TODO: check the transaction date changes
        Assertions.assertThat(feeTypes)
            .as("The fee type with the updated name is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(FeeTypeEntities.nameChange());
    }

    @Test
    @DisplayName("When changing a fee type name, then it is returned")
    @PositiveFeeType
    void testSave_ChangeName_ReturnedData() {
        final FeeType created;
        final FeeType feeType;

        // GIVEN
        feeType = FeeTypes.nameChange();

        // WHEN
        created = repository.save(feeType);

        // THEN

        Assertions.assertThat(created)
            .as("When changing a fee type name, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(FeeTypes.nameChange());
    }

    @Test
    @DisplayName("When valid data is saved, then the data is persisted")
    void testSave_PersistedData() {
        final Iterable<FeeTypeEntity> feeTypes;
        final FeeType                 feeType;

        // GIVEN
        feeType = FeeTypes.positive();

        // WHEN
        repository.save(feeType);

        // THEN
        feeTypes = springRepository.findAll();

        Assertions.assertThat(feeTypes)
            .as("The fee type is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number")
            .isEqualTo(FeeTypeEntities.positive());
    }

    @Test
    @DisplayName("When the component is queried, then the created data is returned")
    @PositiveFeeType
    @ActiveMember
    @FeeTransaction
    void testSave_ReturnedData() {
        final FeeType created;
        final FeeType feeType;

        // GIVEN
        feeType = FeeTypes.positive();

        // WHEN
        created = repository.save(feeType);

        // THEN
        Assertions.assertThat(created)
            .as("When the component is queried, then the created data is returned")
            .isEqualTo(FeeTypes.positive());
    }

}
