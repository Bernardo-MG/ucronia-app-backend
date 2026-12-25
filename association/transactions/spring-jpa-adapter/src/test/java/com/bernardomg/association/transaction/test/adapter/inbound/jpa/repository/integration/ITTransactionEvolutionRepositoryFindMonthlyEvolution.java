
package com.bernardomg.association.transaction.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.time.Month;
import java.util.Collection;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.transaction.TestApplication;
import com.bernardomg.association.transaction.domain.model.TransactionEvolutionMonth;
import com.bernardomg.association.transaction.domain.repository.TransactionEvolutionRepository;
import com.bernardomg.association.transaction.test.configuration.argument.CurrentAndPreviousMonthProvider;
import com.bernardomg.association.transaction.test.configuration.data.annotation.DecimalsAddZeroTransaction;
import com.bernardomg.association.transaction.test.configuration.data.annotation.FullTransactionYear;
import com.bernardomg.association.transaction.test.configuration.data.annotation.MultipleTransactionsSameMonth;
import com.bernardomg.association.transaction.test.configuration.factory.TransactionEvolutionMonths;
import com.bernardomg.association.transaction.test.util.initializer.TransactionInitializer;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.test.annotation.IntegrationTest;
import com.bernardomg.test.configuration.argument.AroundZeroArgumentsProvider;
import com.bernardomg.test.configuration.argument.DecimalArgumentsProvider;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("TransactionEvolutionRepository - findEvolution")
class ITTransactionEvolutionRepositoryFindMonthlyEvolution {

    @Autowired
    private TransactionEvolutionRepository repository;

    @Autowired
    private TransactionInitializer         transactionInitializer;

    @ParameterizedTest(name = "Amount: {0}")
    @ArgumentsSource(AroundZeroArgumentsProvider.class)
    @DisplayName("When values are around zero, then the correct amounts are returned")
    void testFindEvolution_AroundZero(final Float amount) {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        transactionInitializer.registerCurrentMonth(amount);

        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When values are around zero, then the correct amounts are returned")
            .singleElement()
            .isEqualTo(TransactionEvolutionMonths.currentMonth(amount));
    }

    @Test
    @DisplayName("When the component is queried, then evolution for the end of the current month is returned")
    void testFindEvolution_CurrentMonthEnd() {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        transactionInitializer.registerCurrentMonthEnd(1F);

        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When the component is queried, then evolution for the end of the current month is returned")
            .singleElement()
            .isEqualTo(TransactionEvolutionMonths.currentMonth(1));
    }

    @Test
    @DisplayName("When the component is queried, then evolution for the start of the current month is returned")
    void testFindEvolution_CurrentMonthStart() {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        transactionInitializer.registerCurrentMonthStart(1F);

        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When the component is queried, then evolution for the start of the current month is returned")
            .singleElement()
            .isEqualTo(TransactionEvolutionMonths.currentMonth(1));
    }

    @ParameterizedTest(name = "Date: {0}")
    @ArgumentsSource(CurrentAndPreviousMonthProvider.class)
    @DisplayName("When monthly evolution is requested, then current and adjacent months are returned")
    void testFindEvolution_Dates(final Instant date) {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        transactionInitializer.registerAt(date);

        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("The expected monthly evolution is returned")
            .singleElement()
            .isEqualTo(TransactionEvolutionMonths.forAmount(date, 1F));
    }

    @ParameterizedTest(name = "Amount: {0}")
    @ArgumentsSource(DecimalArgumentsProvider.class)
    @DisplayName("When decimal values are used, then the correct amounts are returned")
    void testFindEvolution_Decimal(final Float amount) {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        transactionInitializer.registerCurrentMonth(amount);

        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When decimal values are used, then the correct amounts are returned")
            .singleElement()
            .isEqualTo(TransactionEvolutionMonths.currentMonth(amount));
    }

    @Test
    @DisplayName("When decimal values sum to zero, then the evolution is zero")
    @DecimalsAddZeroTransaction
    void testFindEvolution_DecimalsAddUpToZero() {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When decimal values sum to zero, then the evolution is zero")
            .singleElement()
            .isEqualTo(TransactionEvolutionMonths.forAmount(0F));
    }

    @Test
    @DisplayName("When there is a full year, then it returns twelve months")
    @FullTransactionYear
    void testFindEvolution_FullYear() {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When there is a full year, then it returns twelve months")
            .containsExactly(TransactionEvolutionMonths.forAmount(Month.JANUARY, 1, 1),
                TransactionEvolutionMonths.forAmount(Month.FEBRUARY, 1, 2),
                TransactionEvolutionMonths.forAmount(Month.MARCH, 1, 3),
                TransactionEvolutionMonths.forAmount(Month.APRIL, 1, 4),
                TransactionEvolutionMonths.forAmount(Month.MAY, 1, 5),
                TransactionEvolutionMonths.forAmount(Month.JUNE, 1, 6),
                TransactionEvolutionMonths.forAmount(Month.JULY, 1, 7),
                TransactionEvolutionMonths.forAmount(Month.AUGUST, 1, 8),
                TransactionEvolutionMonths.forAmount(Month.SEPTEMBER, 1, 9),
                TransactionEvolutionMonths.forAmount(Month.OCTOBER, 1, 10),
                TransactionEvolutionMonths.forAmount(Month.NOVEMBER, 1, 11),
                TransactionEvolutionMonths.forAmount(Month.DECEMBER, 1, 12));
    }

    @Test
    @DisplayName("When the component is queried, then evolution for the current month is returned")
    void testFindEvolution_MonthStart() {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        transactionInitializer.registerCurrentMonth(1F);

        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When the component is queried, then evolution for the current month is returned")
            .singleElement()
            .isEqualTo(TransactionEvolutionMonths.currentMonth(1));
    }

    @Test
    @DisplayName("When there are multiple transactions for a single month, then it returns a single month")
    @MultipleTransactionsSameMonth
    void testFindEvolution_Multiple() {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When there are multiple transactions for a single month, then it returns a single month")
            .singleElement()
            .isEqualTo(TransactionEvolutionMonths.forAmount(5F));
    }

    @Test
    @DisplayName("When the next month is queried, then no evolution for the next month")
    void testFindEvolution_NextMonth() {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        transactionInitializer.registerNextMonth(1F);

        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When the next month is queried, then no evolution for the next month")
            .isEmpty();
    }

    @Test
    @DisplayName("When there is no data, then it returns nothing")
    void testFindEvolution_NoData() {
        final Collection<TransactionEvolutionMonth> evolutions;
        final Sorting                               sorting;

        // GIVEN
        sorting = Sorting.unsorted();

        // WHEN
        evolutions = repository.findEvolution(null, null, sorting);

        // THEN
        Assertions.assertThat(evolutions)
            .as("When there is no data, then it returns nothing")
            .isEmpty();
    }

}
