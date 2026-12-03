
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.filter.ActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("ActivityRepository - visibility")
@Sql("/db/queries/calendarInfo/visibility.sql")
class ITActivityRepositoryVisibility {

    @Autowired
    private ActivityRepository repository;

    @Test
    @DisplayName("When management reads activities, then all activities are returned")
    void testFindAll_Management() {
        final Page<Activity> activities;
        final ActivityFilter filter;

        // GIVEN
        filter = new ActivityFilter(Optional.empty(), Optional.empty(), Optional.empty());

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 10), Sorting.unsorted());

        // THEN
        Assertions.assertThat(activities.content())
            .extracting(Activity::number)
            .containsExactly(10L, 11L, 12L);
        Assertions.assertThat(activities.totalElements())
            .isEqualTo(3);
    }

    @Test
    @DisplayName("When a member reads activities, then all published activities are returned")
    void testFindAll_Members() {
        final Page<Activity> activities;
        final ActivityFilter filter;

        // GIVEN
        filter = new ActivityFilter(Optional.empty(), Optional.empty(), Optional.of(CalendarVisibility.MEMBERS));

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 10), Sorting.unsorted());

        // THEN
        Assertions.assertThat(activities.content())
            .extracting(Activity::number)
            .containsExactly(10L, 11L);
        Assertions.assertThat(activities.totalElements())
            .isEqualTo(2);
    }

    @Test
    @DisplayName("When a public reader lists activities, then private and draft activities are excluded")
    void testFindAll_Public() {
        final Page<Activity> activities;
        final ActivityFilter filter;

        // GIVEN
        filter = new ActivityFilter(Optional.empty(), Optional.empty(), Optional.of(CalendarVisibility.PUBLIC));

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 10), Sorting.unsorted());

        // THEN
        Assertions.assertThat(activities.content())
            .extracting(Activity::number)
            .containsExactly(10L);
        Assertions.assertThat(activities.totalElements())
            .isEqualTo(1);
    }

    @Test
    @DisplayName("When a member reads a members activity, then the activity is returned")
    void testFindOne_Members() {
        final Optional<Activity> activity;

        // WHEN
        activity = repository.findOne(11L, Optional.of(CalendarVisibility.MEMBERS));

        // THEN
        Assertions.assertThat(activity)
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
            .isEmpty();
    }

    @Test
    @DisplayName("When a public reader reads a members activity, then no activity is returned")
    void testFindOne_Public_MembersActivity() {
        final Optional<Activity> activity;

        // WHEN
        activity = repository.findOne(11L, Optional.of(CalendarVisibility.PUBLIC));

        // THEN
        Assertions.assertThat(activity)
            .isEmpty();
    }

}
