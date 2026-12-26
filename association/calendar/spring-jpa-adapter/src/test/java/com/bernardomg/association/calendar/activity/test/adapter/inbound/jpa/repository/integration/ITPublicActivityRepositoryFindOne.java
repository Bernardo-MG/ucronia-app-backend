
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.activity.domain.repository.PublicActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.ActivityVisibilityData;
import com.bernardomg.association.calendar.activity.test.configuration.factory.PublicActivities;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaPublicActivityRepository - findOne")
@ActivityVisibilityData
class ITPublicActivityRepositoryFindOne {

    @Autowired
    private PublicActivityRepository repository;

    @Test
    @DisplayName("When a member reads a published public activity, then it is returned")
    void testFindOne_Member_PublicActivity() {
        final Optional<PublicActivity> activity;

        // WHEN
        activity = repository.findOne(10L, CalendarVisibility.MEMBERS);

        // THEN
        Assertions.assertThat(activity)
            .as("The complete public activity is available to members")
            .get()
            .usingRecursiveComparison()
            .isEqualTo(PublicActivities.publicActivity());
    }

    @Test
    @DisplayName("When a member reads a members-only activity, then the activity is returned")
    void testFindOne_Members() {
        final Optional<PublicActivity> activity;

        // WHEN
        activity = repository.findOne(11L, CalendarVisibility.MEMBERS);

        // THEN
        Assertions.assertThat(activity)
            .as("The complete members activity is returned")
            .get()
            .usingRecursiveComparison()
            .isEqualTo(PublicActivities.membersActivity());
    }

    @Test
    @DisplayName("When a member reads a draft activity, then no activity is returned")
    void testFindOne_Members_DraftActivity() {
        final Optional<PublicActivity> activity;

        // WHEN
        activity = repository.findOne(12L, CalendarVisibility.MEMBERS);

        // THEN
        Assertions.assertThat(activity)
            .as("When a member reads a draft activity, then no activity is returned")
            .isEmpty();
    }

    @Test
    @DisplayName("When a public reader reads a published public activity, then it is returned")
    void testFindOne_Public() {
        final Optional<PublicActivity> activity;

        // WHEN
        activity = repository.findOne(10L, CalendarVisibility.PUBLIC);

        // THEN
        Assertions.assertThat(activity)
            .as("The complete public activity is returned")
            .get()
            .usingRecursiveComparison()
            .isEqualTo(PublicActivities.publicActivity());
    }

    @Test
    @DisplayName("When a public reader reads a draft activity, then no activity is returned")
    void testFindOne_Public_DraftActivity() {
        final Optional<PublicActivity> activity;

        // WHEN
        activity = repository.findOne(12L, CalendarVisibility.PUBLIC);

        // THEN
        Assertions.assertThat(activity)
            .as("A draft activity is not accessible to public readers")
            .isEmpty();
    }

    @Test
    @DisplayName("When a public reader reads a members-only activity, then no activity is returned")
    void testFindOne_Public_MembersActivity() {
        final Optional<PublicActivity> activity;

        // WHEN
        activity = repository.findOne(11L, CalendarVisibility.PUBLIC);

        // THEN
        Assertions.assertThat(activity)
            .as("When a public reader reads a members-only activity, then no activity is returned")
            .isEmpty();
    }

}
