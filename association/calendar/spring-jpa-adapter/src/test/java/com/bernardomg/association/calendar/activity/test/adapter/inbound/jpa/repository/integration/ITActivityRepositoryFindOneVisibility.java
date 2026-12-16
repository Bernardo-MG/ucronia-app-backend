
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.ActivityVisibilityData;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("ActivityRepository - findOne")
@ActivityVisibilityData
class ITActivityRepositoryFindOneVisibility {

    @Autowired
    private ActivityRepository repository;

    @Test
    @DisplayName("When a member reads a members-only activity, then the activity is returned")
    void testFindOne_Members() {
        final Optional<Activity> activity;

        // WHEN
        activity = repository.findOne(11L, Optional.of(CalendarVisibility.MEMBERS));

        // THEN
        Assertions.assertThat(activity)
            .as("When a member reads a members-only activity, then the activity is returned")
            .get()
            .extracting(Activity::visibility)
            .isEqualTo(CalendarVisibility.MEMBERS);
    }

    @Test
    @DisplayName("When a member reads a draft activity, then no activity is returned")
    void testFindOne_Members_DraftActivity() {
        final Optional<Activity> activity;

        // WHEN
        activity = repository.findOne(12L, Optional.of(CalendarVisibility.MEMBERS));

        // THEN
        Assertions.assertThat(activity)
            .as("When a member reads a draft activity, then no activity is returned")
            .isEmpty();
    }

    @Test
    @DisplayName("When a public reader reads a members-only activity, then no activity is returned")
    void testFindOne_Public_MembersActivity() {
        final Optional<Activity> activity;

        // WHEN
        activity = repository.findOne(11L, Optional.of(CalendarVisibility.PUBLIC));

        // THEN
        Assertions.assertThat(activity)
            .as("When a public reader reads a members-only activity, then no activity is returned")
            .isEmpty();
    }

}
