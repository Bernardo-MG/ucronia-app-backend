
package com.bernardomg.association.calendar.game.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.game.adapter.inbound.jpa.model.ScheduledGameEntity;
import com.bernardomg.association.calendar.game.adapter.inbound.jpa.repository.ScheduledGameSpringRepository;
import com.bernardomg.association.calendar.game.domain.model.ScheduledGame;
import com.bernardomg.association.calendar.game.domain.repository.ScheduledGameRepository;
import com.bernardomg.association.calendar.game.test.configuration.data.annotation.WeeklyScheduledGame;
import com.bernardomg.association.calendar.game.test.configuration.factory.ScheduledGames;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaScheduledGameRepository - save")
class ITScheduledGameRepositorySaveAudit {

    @Autowired
    private ScheduledGameRepository       repository;

    @Autowired
    private ScheduledGameSpringRepository springRepository;

    @Test
    @DisplayName("When a scheduled game is created, then the creation timestamp is returned")
    @ValidProfile
    void testSave_Created_CreationAudit() {
        final ScheduledGame scheduledGame;
        final ScheduledGame saved;

        // GIVEN
        scheduledGame = ScheduledGames.draft();

        // WHEN
        saved = repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a scheduled game is created, then the update timestamp is not set")
    @ValidProfile
    void testSave_Created_NoUpdateAudit() {
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.draft();

        // WHEN
        repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new scheduled game has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the scheduled game title changes, then the original creation timestamp is preserved in the database")
    @WeeklyScheduledGame
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final ScheduledGame                 scheduledGame;
        final ScheduledGameEntity           existing;
        final Instant                       createdAt;
        final Iterable<ScheduledGameEntity> scheduledGames;

        // GIVEN
        scheduledGame = ScheduledGames.titleChange();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(scheduledGame);

        // THEN
        scheduledGames = springRepository.findAll();

        Assertions.assertThat(scheduledGames)
            .as("When the scheduled game title changes, then the original creation timestamp is preserved in the database")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the scheduled game title changes, then the original creation timestamp is returned")
    @WeeklyScheduledGame
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final ScheduledGame       scheduledGame;
        final ScheduledGameEntity existing;
        final Instant             createdAt;
        final ScheduledGame       saved;

        // GIVEN
        scheduledGame = ScheduledGames.titleChange();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("When the scheduled game title changes, then the original creation timestamp is returned")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the scheduled game title changes, then the update timestamp is recorded")
    @WeeklyScheduledGame
    void testSave_Existing_UpdateAudit() {
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.titleChange();

        // WHEN
        repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
