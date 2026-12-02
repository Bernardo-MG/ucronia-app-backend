
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.MultipleDayActivity;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.SingleDayActivity;
import com.bernardomg.association.calendar.activity.test.configuration.factory.ActivityConstants;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarDateSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarInfoSpringRepository;
import com.bernardomg.association.calendar.game.domain.repository.ScheduledGameRepository;
import com.bernardomg.association.calendar.game.test.configuration.data.annotation.WeeklyScheduledGame;
import com.bernardomg.association.calendar.game.test.configuration.factory.ScheduledGameConstants;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("ActivityRepository - delete")
class ITActivityRepositoryDelete {

    @Autowired
    private CalendarDateSpringRepository dateRepository;

    @Autowired
    private ActivityRepository           repository;

    @Autowired
    private ScheduledGameRepository      scheduledGameRepository;

    @Autowired
    private CalendarInfoSpringRepository springRepository;

    @Test
    @DisplayName("When there is no data, then nothing is deleted")
    void testDelete_NoData() {
        // WHEN
        repository.delete(ActivityConstants.NUMBER);

        // THEN
        Assertions.assertThat(springRepository.count())
            .as("When there is no data, then nothing is deleted")
            .isZero();
    }

    @Test
    @DisplayName("When deleting an activity, then its dates are also deleted")
    @MultipleDayActivity
    void testDelete_RemovesDates() {
        // WHEN
        repository.delete(ActivityConstants.NUMBER);

        // THEN
        Assertions.assertThat(dateRepository.findAll())
            .as("When deleting an activity, then its dates are also deleted")
            .isEmpty();
    }

    @Test
    @DisplayName("When the activity exists, then it is removed")
    @SingleDayActivity
    void testDelete_RemovesEntity() {
        // WHEN
        repository.delete(ActivityConstants.NUMBER);

        // THEN
        Assertions.assertThat(springRepository.count())
            .as("When the activity exists, then it is removed")
            .isZero();
    }

    @Test
    @DisplayName("When deleting a scheduled game as an activity, then the game is retained")
    @WeeklyScheduledGame
    void testDelete_ScheduledGame() {
        // WHEN
        repository.delete(ScheduledGameConstants.NUMBER);

        // THEN
        Assertions.assertThat(scheduledGameRepository.exists(ScheduledGameConstants.NUMBER))
            .as("When deleting a scheduled game as an activity, then the game is retained")
            .isTrue();
    }

}
