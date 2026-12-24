
package com.bernardomg.association.fee.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.time.Month;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.adapter.inbound.jpa.model.FeeEntity;
import com.bernardomg.association.fee.adapter.inbound.jpa.model.FeeTransactionEntity;
import com.bernardomg.association.fee.adapter.inbound.jpa.repository.FeeSpringRepository;
import com.bernardomg.association.fee.adapter.inbound.jpa.repository.FeeTransactionSpringRepository;
import com.bernardomg.association.fee.domain.exception.MissingFeeTransactionException;
import com.bernardomg.association.fee.domain.model.Fee;
import com.bernardomg.association.fee.domain.repository.FeeRepository;
import com.bernardomg.association.fee.test.configuration.data.annotation.NotPaidFee;
import com.bernardomg.association.fee.test.configuration.data.annotation.PaidFee;
import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.fee.test.configuration.factory.FeeConstants;
import com.bernardomg.association.fee.test.configuration.factory.FeeEntities;
import com.bernardomg.association.fee.test.configuration.factory.FeeTransactionEntities;
import com.bernardomg.association.fee.test.configuration.factory.Fees;
import com.bernardomg.association.fee.test.configuration.factory.TransactionConstants;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMember;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.association.transaction.test.configuration.data.annotation.FeeTransaction;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaFeeRepository - saveAll")
class ITFeeRepositorySaveAll {

    @Autowired
    private FeeRepository                  repository;

    @Autowired
    private FeeSpringRepository            springRepository;

    @Autowired
    private FeeTransactionSpringRepository transactionSpringRepository;

    @Test
    @DisplayName("When there is no data, then nothing is saved")
    @PositiveFeeType
    @ValidProfile
    @FeeTransaction
    void testSaveAll_Empty() {
        final Collection<Fee> fees;

        // WHEN
        fees = repository.saveAll(List.of());

        // THEN
        Assertions.assertThat(fees)
            .as("When there is no data, then nothing is saved")
            .isEmpty();
    }

    @Test
    @DisplayName("When saving fees with a missing transaction, then saving fails")
    @PositiveFeeType
    @ActiveMember
    void testSaveAll_MissingTransaction() {
        final Fee              fee;
        final ThrowingCallable action;

        // GIVEN
        fee = Fees.paid();

        // WHEN
        action = () -> repository.saveAll(List.of(fee));

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("When saving fees with a missing transaction, then saving fails")
            .isInstanceOf(MissingFeeTransactionException.class);
    }

    @Test
    @DisplayName("When a not paid fee, then it is persisted")
    @PositiveFeeType
    @ActiveMember
    void testSaveAll_NotPaid_PersistedData() {
        final Iterable<FeeEntity> fees;
        final Fee                 fee;

        // GIVEN
        fee = Fees.notPaid();

        // WHEN
        repository.saveAll(List.of(fee));

        // THEN
        fees = springRepository.findAll();

        Assertions.assertThat(fees)
            .as("When a not paid fee, then it is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "member.id", "member.contactChannels.id", "memberId", "feeType.id", "transaction.id",
                "audit", "member.audit", "transaction.audit")
            .isEqualTo(FeeEntities.notPaid());
    }

    @Test
    @DisplayName("When a not paid fee, then it is returned")
    @PositiveFeeType
    @ValidProfile
    void testSaveAll_NotPaid_ReturnedData() {
        final Collection<Fee> created;
        final Fee             fee;

        // GIVEN
        fee = Fees.notPaid();

        // WHEN
        created = repository.saveAll(List.of(fee));

        // THEN
        Assertions.assertThat(created)
            .as("When a not paid fee, then it is returned")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Fees.notPaid());
    }

    @Test
    @DisplayName("When changing a fee date, then it is persisted")
    @PositiveFeeType
    @ActiveMember
    @FeeTransaction
    @NotPaidFee
    void testSaveAll_Paid_ChangeDate_PersistedData() {
        final Iterable<FeeEntity> fees;
        final Fee                 fee;
        final Instant             date;

        // GIVEN
        date = ZonedDateTime.now()
            .plus(1, ChronoUnit.MONTHS)
            .toInstant();
        fee = Fees.paidAtDate(date);

        // WHEN
        repository.saveAll(List.of(fee));

        // THEN
        fees = springRepository.findAll();

        Assertions.assertThat(fees)
            .as("When changing a fee date, then it is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "member.id", "member.contactChannels.id", "memberId", "feeType.id", "transaction.id",
                "audit", "member.audit", "transaction.audit")
            .isEqualTo(FeeEntities.paidAtDate(date));
    }

    @Test
    @DisplayName("When changing a fee date, then it is persisted in the transaction")
    @PositiveFeeType
    @ValidProfile
    @PaidFee
    void testSaveAll_Paid_ChangeDate_PersistedTransaction() {
        final Fee                            fee;
        final Instant                        date;
        final Iterable<FeeTransactionEntity> transactions;

        // GIVEN
        date = ZonedDateTime.now()
            .plus(1, ChronoUnit.MONTHS)
            .toInstant();
        fee = Fees.paidAtDate(date);

        // WHEN
        repository.saveAll(List.of(fee));

        // THEN
        transactions = transactionSpringRepository.findAll();

        Assertions.assertThat(transactions)
            .as("When changing a fee date, then it is persisted in the transaction")
            .hasSize(1)
            .first()
            .extracting(FeeTransactionEntity::getDate)
            .isEqualTo(date);
    }

    @Test
    @DisplayName("When changing a fee date, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @FeeTransaction
    @NotPaidFee
    void testSaveAll_Paid_ChangeDate_ReturnedData() {
        final Iterable<Fee> created;
        final Fee           fee;
        final Instant       date;

        // GIVEN
        date = ZonedDateTime.now()
            .plus(1, ChronoUnit.MONTHS)
            .toInstant();
        fee = Fees.paidAtDate(date);

        // WHEN
        created = repository.saveAll(List.of(fee));

        // THEN

        Assertions.assertThat(created)
            .as("When changing a fee date, then it is returned")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "member.id", "memberId", "transaction.id", "audit")
            .isEqualTo(Fees.paidAtDate(date));
    }

    @Test
    @DisplayName("When a paid fee, then it is persisted")
    @PositiveFeeType
    @ActiveMember
    @FeeTransaction
    void testSaveAll_Paid_PersistedData() {
        final Iterable<FeeEntity> fees;
        final Fee                 fee;

        // GIVEN
        fee = Fees.paid();

        // WHEN
        repository.saveAll(List.of(fee));

        // THEN
        fees = springRepository.findAll();

        Assertions.assertThat(fees)
            .as("When a paid fee, then it is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "member.id", "member.contactChannels.id", "memberId", "feeType.id", "transaction.id",
                "audit", "member.audit", "transaction.audit")
            .isEqualTo(FeeEntities.paid());
    }

    @Test
    @DisplayName("When a fee with a transaction is saved, then the fee-to-transaction relationship is persisted")
    @PositiveFeeType
    @ValidProfile
    @FeeTransaction
    void testSaveAll_Paid_PersistedRelationship() {
        final Fee                  fee;
        final FeeEntity            feeEntity;
        final FeeTransactionEntity transactionEntity;

        // GIVEN
        fee = Fees.paid();

        // WHEN
        repository.saveAll(List.of(fee));

        // THEN
        feeEntity = springRepository.findAll()
            .iterator()
            .next();
        transactionEntity = transactionSpringRepository.findAll()
            .iterator()
            .next();

        Assertions.assertThat(feeEntity)
            .as("When a fee with a transaction is saved, then the fee-to-transaction relationship is persisted")
            .extracting(FeeEntity::getTransaction)
            .extracting(FeeTransactionEntity::getId)
            .isEqualTo(transactionEntity.getId());
    }

    @Test
    @DisplayName("When a fee is saved, then its transaction is persisted")
    @PositiveFeeType
    @ValidProfile
    @FeeTransaction
    void testSaveAll_Paid_PersistedTransaction() {
        final Iterable<FeeTransactionEntity> transactions;
        final Fee                            fee;

        // GIVEN
        fee = Fees.paid();

        // WHEN
        repository.saveAll(List.of(fee));

        // THEN
        transactions = transactionSpringRepository.findAll();

        Assertions.assertThat(transactions)
            .as("When a fee is saved, then its transaction is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(FeeTransactionEntities.februaryFee());
    }

    @Test
    @DisplayName("When a paid fee, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @FeeTransaction
    void testSaveAll_Paid_ReturnedData() {
        final Collection<Fee> fees;
        final Fee             fee;

        // GIVEN
        fee = Fees.paid();

        // WHEN
        fees = repository.saveAll(List.of(fee));

        // THEN
        Assertions.assertThat(fees)
            .as("When a paid fee, then it is returned")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Fees.paid());
    }

    @Test
    @DisplayName("When fees share a fee type and a transaction, then both retain the relationships")
    @PositiveFeeType
    @ValidProfile
    @FeeTransaction
    void testSaveAll_SharedFeeTypeAndTransaction() {
        final Fee   first;
        final Fee   second;
        final Tuple relationships;

        // GIVEN
        first = Fees.paidForMonth(Month.JANUARY.getValue(), TransactionConstants.INDEX);
        second = Fees.paidForMonth(Month.FEBRUARY.getValue(), TransactionConstants.INDEX);
        relationships = Assertions.tuple(FeeConstants.FEE_TYPE_NUMBER, TransactionConstants.INDEX);

        // WHEN
        repository.saveAll(List.of(first, second));

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("Both persisted fees reference the same fee type and transaction")
            .extracting(entity -> entity.getFeeType()
                .getNumber(),
                entity -> entity.getTransaction()
                    .getIndex())
            .containsExactly(relationships, relationships);
    }

}
