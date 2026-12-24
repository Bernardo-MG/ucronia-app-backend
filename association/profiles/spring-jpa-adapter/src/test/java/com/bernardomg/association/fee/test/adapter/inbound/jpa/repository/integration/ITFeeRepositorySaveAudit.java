
package com.bernardomg.association.fee.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.adapter.inbound.jpa.repository.FeeSpringRepository;
import com.bernardomg.association.fee.domain.model.Fee;
import com.bernardomg.association.fee.domain.repository.FeeRepository;
import com.bernardomg.association.fee.test.configuration.data.annotation.NotPaidFee;
import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.fee.test.configuration.factory.Fees;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMember;
import com.bernardomg.association.transaction.test.configuration.data.annotation.FeeTransaction;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaFeeRepository - save")
class ITFeeRepositorySaveAudit {

    @Autowired
    private FeeRepository       repository;

    @Autowired
    private FeeSpringRepository springRepository;

    @Test
    @DisplayName("When a fee is created, then the creation timestamp is returned")
    @PositiveFeeType
    @ActiveMember
    void testSave_Created_CreationAudit() {
        final Fee fee;
        final Fee saved;

        // GIVEN
        fee = Fees.notPaid();

        // WHEN
        saved = repository.save(fee);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a fee is created, then the update timestamp is not set")
    @PositiveFeeType
    @ActiveMember
    void testSave_Created_NoUpdateAudit() {
        final Fee fee;

        // GIVEN
        fee = Fees.notPaid();

        // WHEN
        repository.save(fee);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new fee has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When an unpaid fee is paid, then the original creation timestamp is preserved")
    @PositiveFeeType
    @ActiveMember
    @NotPaidFee
    @FeeTransaction
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Fee     fee;
        final Instant createdAt;

        // GIVEN
        fee = Fees.paid();
        createdAt = Objects.requireNonNull(springRepository.findByMemberNumberAndMonth(fee.member()
            .number(), fee.month())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(fee);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When an unpaid fee is paid, then the original creation timestamp is returned")
    @PositiveFeeType
    @ActiveMember
    @NotPaidFee
    @FeeTransaction
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Fee     fee;
        final Fee     saved;
        final Instant createdAt;

        // GIVEN
        fee = Fees.paid();
        createdAt = Objects.requireNonNull(springRepository.findByMemberNumberAndMonth(fee.member()
            .number(), fee.month())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(fee);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When an unpaid fee is paid, then the update timestamp is recorded")
    @PositiveFeeType
    @ActiveMember
    @NotPaidFee
    @FeeTransaction
    void testSave_Existing_UpdateAudit() {
        final Fee fee;

        // GIVEN
        fee = Fees.paid();

        // WHEN
        repository.save(fee);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
