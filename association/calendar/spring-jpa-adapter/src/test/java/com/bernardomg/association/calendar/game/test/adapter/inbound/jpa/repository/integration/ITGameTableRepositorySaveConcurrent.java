
package com.bernardomg.association.calendar.game.test.adapter.inbound.jpa.repository.integration;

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
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.game.domain.model.GameTable;
import com.bernardomg.association.calendar.game.domain.repository.GameTableRepository;
import com.bernardomg.association.calendar.test.configuration.data.annotation.CleanConcurrentCalendarCreations;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaGameTableRepository - save")
@CleanConcurrentCalendarCreations
class ITGameTableRepositorySaveConcurrent {

    @Autowired
    private GameTableRepository repository;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DisplayName("When two game tables are created concurrently, then they receive distinct consecutive numbers")
    void testSave_ConcurrentCreation_UniqueNumbers() throws Exception {
        final GameTable         first;
        final GameTable         second;
        final CyclicBarrier     barrier;
        final ExecutorService   executor;
        final Future<GameTable> firstSave;
        final Future<GameTable> secondSave;
        final List<Long>        numbers;

        // GIVEN
        first = new GameTable(0, "Concurrent game table A", "A table");
        second = new GameTable(0, "Concurrent game table B", "A table");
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
                return repository.save(second);
            });

            numbers = List.of(firstSave.get(20, TimeUnit.SECONDS)
                .number(),
                secondSave.get(20, TimeUnit.SECONDS)
                    .number());
        }

        // THEN
        Assertions.assertThat(numbers)
            .as("Both creations receive distinct consecutive numbers")
            .containsExactlyInAnyOrder(1L, 2L);
    }

}
