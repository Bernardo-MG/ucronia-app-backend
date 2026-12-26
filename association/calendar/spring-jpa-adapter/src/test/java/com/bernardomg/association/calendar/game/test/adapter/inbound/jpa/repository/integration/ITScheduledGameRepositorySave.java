
package com.bernardomg.association.calendar.game.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.ActivityForNumbering;
import com.bernardomg.association.calendar.game.adapter.inbound.jpa.model.ScheduledGameEntity;
import com.bernardomg.association.calendar.game.adapter.inbound.jpa.repository.ScheduledGameSpringRepository;
import com.bernardomg.association.calendar.game.domain.model.ScheduledGame;
import com.bernardomg.association.calendar.game.domain.repository.ScheduledGameRepository;
import com.bernardomg.association.calendar.game.test.configuration.data.annotation.ValidTable;
import com.bernardomg.association.calendar.game.test.configuration.data.annotation.WeeklyScheduledGame;
import com.bernardomg.association.calendar.game.test.configuration.factory.ScheduledGameConstants;
import com.bernardomg.association.calendar.game.test.configuration.factory.ScheduledGames;
import com.bernardomg.association.calendar.game.test.factory.ScheduledGameEntities;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaScheduledGameRepository - save")
class ITScheduledGameRepositorySave {

    @Autowired
    private ScheduledGameRepository       repository;

    @Autowired
    private ScheduledGameSpringRepository springRepository;

    @Test
    @DisplayName("When a campaign is saved, then it is persisted")
    @ValidProfile
    void testSave_Campaign_PersistedData() {
        final Iterable<ScheduledGameEntity> scheduledGames;
        final ScheduledGame                 scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.weeklyCampaign();

        // WHEN
        repository.save(scheduledGame);

        // THEN
        scheduledGames = springRepository.findAll();

        Assertions.assertThat(scheduledGames)
            .as("The scheduled game with a table is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number", "master.id", "master.number", "table.id", "audit")
            .isEqualTo(ScheduledGameEntities.weeklyCampaign());
    }

    @Test
    @DisplayName("When creating a campaign, then it is returned")
    @ValidProfile
    void testSave_Campaign_ReturnedData() {
        final ScheduledGame created;
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.weeklyOneshot();

        // WHEN
        created = repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(created)
            .as("When creating a campaign, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(ScheduledGames.weeklyOneshot());
    }

    @Test
    @DisplayName("When a draft scheduled game is saved, then it is persisted")
    @ValidProfile
    void testSave_Draft_PersistedData() {
        final Iterable<ScheduledGameEntity> scheduledGames;
        final ScheduledGame                 scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.draft();

        // WHEN
        repository.save(scheduledGame);

        // THEN
        scheduledGames = springRepository.findAll();

        Assertions.assertThat(scheduledGames)
            .as("The scheduled game with a table is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number", "master.id", "master.number", "table.id", "audit")
            .isEqualTo(ScheduledGameEntities.draft());
    }

    @Test
    @DisplayName("When creating a draft scheduled game, then it is returned")
    @ValidProfile
    void testSave_Draft_ReturnedData() {
        final ScheduledGame created;
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.draft();

        // WHEN
        created = repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(created)
            .as("When creating a draft scheduled game, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(ScheduledGames.draft());
    }

    @Test
    @DisplayName("When saving a game with unchanged recurrence, then recurrence evaluation is preserved")
    @WeeklyScheduledGame
    void testSave_Existing_RetainsRecurrenceEvaluation() {
        final ScheduledGame                 scheduledGame;
        final Instant                       evaluatedAt;
        final Iterable<ScheduledGameEntity> scheduledGames;

        // GIVEN
        scheduledGame = ScheduledGames.weeklyOneshotPublished();
        evaluatedAt = Instant.parse("2025-01-01T00:00:00Z");

        // WHEN
        repository.save(scheduledGame);

        // THEN
        scheduledGames = springRepository.findAll();

        Assertions.assertThat(scheduledGames)
            .as("When saving a game with unchanged recurrence, then recurrence evaluation is preserved")
            .singleElement()
            .extracting(entity -> entity.getRecurrence()
                .getLastEvaluatedAt())
            .isEqualTo(evaluatedAt);
    }

    @Test
    @ActivityForNumbering
    @ValidProfile
    @DisplayName("When a scheduled game is created after an activity, then it receives the next calendar number")
    void testSave_ExistingActivity_NextNumber() {
        final ScheduledGame scheduledGame;
        final ScheduledGame created;

        // GIVEN
        scheduledGame = ScheduledGames.weeklyOneshot();

        // WHEN
        created = repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(created.number())
            .as("The game receives the next number in the shared calendar series")
            .isEqualTo(ScheduledGameConstants.NUMBER + 1);
    }

    @Test
    @DisplayName("When a oneshot is saved, then it is persisted")
    @ValidProfile
    void testSave_Oneshot_PersistedData() {
        final Iterable<ScheduledGameEntity> scheduledGames;
        final ScheduledGame                 scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.weeklyOneshot();

        // WHEN
        repository.save(scheduledGame);

        // THEN
        scheduledGames = springRepository.findAll();

        Assertions.assertThat(scheduledGames)
            .as("The scheduled game with a table is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number", "master.id", "master.number", "table.id", "audit")
            .isEqualTo(ScheduledGameEntities.weeklyOneshot());
    }

    @Test
    @DisplayName("When creating a oneshot, then it is returned")
    @ValidProfile
    void testSave_Oneshot_ReturnedData() {
        final ScheduledGame created;
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.weeklyOneshot();

        // WHEN
        created = repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(created)
            .as("When creating a oneshot, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(ScheduledGames.weeklyOneshot());
    }

    @Test
    @DisplayName("When a published scheduled game is saved, then it is persisted")
    @ValidProfile
    void testSave_Published_PersistedData() {
        final Iterable<ScheduledGameEntity> scheduledGames;
        final ScheduledGame                 scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.published();

        // WHEN
        repository.save(scheduledGame);

        // THEN
        scheduledGames = springRepository.findAll();

        Assertions.assertThat(scheduledGames)
            .as("The scheduled game with a table is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number", "master.id", "master.number", "table.id", "audit")
            .isEqualTo(ScheduledGameEntities.published());
    }

    @Test
    @DisplayName("When creating a published scheduled game, then it is returned")
    @ValidProfile
    void testSave_Published_ReturnedData() {
        final ScheduledGame created;
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.published();

        // WHEN
        created = repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(created)
            .as("When creating a published scheduled game, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(ScheduledGames.published());
    }

    @Test
    @DisplayName("When changing the title, then the data is persisted")
    @WeeklyScheduledGame
    void testSave_TitleChange_PersistedData() {
        final Iterable<ScheduledGameEntity> scheduledGames;
        final ScheduledGame                 scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.titleChange();

        // WHEN
        repository.save(scheduledGame);

        // THEN
        scheduledGames = springRepository.findAll();

        Assertions.assertThat(scheduledGames)
            .as("When changing the title, then the data is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number", "master.id", "master.number", "audit")
            .isEqualTo(ScheduledGameEntities.titleChange());
    }

    @Test
    @DisplayName("When changing the title, then the data is returned")
    @WeeklyScheduledGame
    void testSave_TitleChange_ReturnedData() {
        final ScheduledGame created;
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.titleChange();

        // WHEN
        created = repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(created)
            .as("When changing the title, then the data is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(ScheduledGames.titleChange());
    }

    @Test
    @DisplayName("When a scheduled game with a table is saved, then it is persisted")
    @ValidProfile
    @ValidTable
    void testSave_WithTable_PersistedData() {
        final Iterable<ScheduledGameEntity> scheduledGames;
        final ScheduledGame                 scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.withTable();

        // WHEN
        repository.save(scheduledGame);

        // THEN
        scheduledGames = springRepository.findAll();

        Assertions.assertThat(scheduledGames)
            .as("The scheduled game with a table is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number", "master.id", "master.number", "table.id", "audit")
            .isEqualTo(ScheduledGameEntities.withTable());
    }

    @Test
    @DisplayName("When creating a scheduled game with a table, then it is returned")
    @ValidProfile
    @ValidTable
    void testSave_WithTable_ReturnedData() {
        final ScheduledGame created;
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.withTable();

        // WHEN
        created = repository.save(scheduledGame);

        // THEN
        Assertions.assertThat(created)
            .as("When creating a scheduled game with a table, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(ScheduledGames.withTable());
    }

}
