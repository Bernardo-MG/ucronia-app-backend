
package com.bernardomg.association.fee.test.adapter.inbound.jpa.repository.integration;

import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.domain.model.FeeTransaction;
import com.bernardomg.association.fee.domain.repository.FeeTransactionRepository;
import com.bernardomg.association.fee.test.configuration.data.annotation.CleanConcurrentTransactions;
import com.bernardomg.association.fee.test.configuration.factory.TransactionConstants;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.JpaTransactionRepository;
import com.bernardomg.association.transaction.domain.model.Transaction;
import com.bernardomg.association.transaction.domain.repository.TransactionRepository;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@Import(JpaTransactionRepository.class)
@DisplayName("JpaFeeTransactionRepository - save")
class ITFeeTransactionRepositorySaveConcurrent {

    @Autowired
    private FeeTransactionRepository repository;

    @Autowired
    private TransactionRepository    transactionRepository;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @CleanConcurrentTransactions
    @DisplayName("When a fee payment and a transaction are created concurrently, then they receive distinct consecutive indexes")
    void testSave_ConcurrentCreation_Indexes() throws Exception {
        final FeeTransaction         first;
        final Transaction            second;
        final CyclicBarrier          barrier;
        final ExecutorService        executor;
        final Future<FeeTransaction> firstSave;
        final Future<Transaction>    secondSave;
        final List<Long>             indexes;

        // GIVEN
        first = new FeeTransaction(0L, TransactionConstants.DATE, TransactionConstants.AMOUNT,
            "Concurrent transaction A");
        second = new Transaction(0L, TransactionConstants.DATE, TransactionConstants.AMOUNT,
            "Concurrent transaction B");
        barrier = new CyclicBarrier(2);
        executor = Executors.newFixedThreadPool(2);

        // WHEN
        try (executor) {
            firstSave = executor.submit(() -> {
                barrier.await(10, TimeUnit.SECONDS);
                return repository.save(first);
            });
            secondSave = executor.submit(() -> {
                barrier.await(10, TimeUnit.SECONDS);
                return transactionRepository.save(second);
            });

            indexes = List.of(firstSave.get(20, TimeUnit.SECONDS)
                .index(),
                secondSave.get(20, TimeUnit.SECONDS)
                    .index());
        }

        // THEN
        Assertions.assertThat(indexes)
            .as("Both transactions are created with distinct consecutive indexes")
            .containsExactlyInAnyOrder(1L, 2L);
    }

}
