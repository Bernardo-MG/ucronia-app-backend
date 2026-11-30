
package com.bernardomg.association.calendar.test.repository.integration;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.factory.Activities;
import com.bernardomg.association.calendar.game.domain.model.ScheduledGame;
import com.bernardomg.association.calendar.game.domain.repository.ScheduledGameRepository;
import com.bernardomg.association.calendar.game.test.configuration.factory.ScheduledGames;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("Calendar - shared number generation")
@ValidProfile
class ITCalendarNumberGeneration {

    @Autowired
    private ActivityRepository      activityRepository;

    @Autowired
    private DataSource              dataSource;

    @Autowired
    private ScheduledGameRepository scheduledGameRepository;

    private final void assertNumberGenerationLocked() throws SQLException {
        // A separate database connection cannot acquire the transaction's allocation lock.
        try (final Connection connection = dataSource.getConnection();
                final Statement statement = connection.createStatement();
                final ResultSet result = statement.executeQuery("SELECT pg_try_advisory_xact_lock(1128352844, 1)")) {
            Assertions.assertThat(result.next())
                .isTrue();
            Assertions.assertThat(result.getBoolean(1))
                .isFalse();
        }
    }

    @Test
    @DisplayName("When creating a game after an activity, then the game receives the next calendar number")
    void testSave_ActivityThenGame() throws SQLException {
        final Activity      activity;
        final ScheduledGame game;

        // WHEN
        activity = activityRepository.save(Activities.singleDay());
        assertNumberGenerationLocked();
        game = scheduledGameRepository.save(ScheduledGames.draft());

        // THEN
        Assertions.assertThat(game.number())
            .isEqualTo(activity.number() + 1);
        Assertions.assertThat(activityRepository.exists(activity.number()))
            .isTrue();
        Assertions.assertThat(scheduledGameRepository.exists(game.number()))
            .isTrue();
    }

    @Test
    @DisplayName("When creating an activity after a game, then the activity receives the next calendar number")
    void testSave_GameThenActivity() throws SQLException {
        final Activity      activity;
        final ScheduledGame game;

        // WHEN
        game = scheduledGameRepository.save(ScheduledGames.draft());
        assertNumberGenerationLocked();
        activity = activityRepository.save(Activities.singleDay());

        // THEN
        Assertions.assertThat(activity.number())
            .isEqualTo(game.number() + 1);
        Assertions.assertThat(activityRepository.exists(activity.number()))
            .isTrue();
        Assertions.assertThat(scheduledGameRepository.exists(game.number()))
            .isTrue();
    }

}
