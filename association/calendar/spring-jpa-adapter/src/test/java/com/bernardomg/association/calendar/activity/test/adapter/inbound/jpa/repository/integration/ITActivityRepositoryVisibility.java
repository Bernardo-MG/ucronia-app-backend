
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.util.Optional;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.filter.ActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.ActivityVisibilityData;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("ActivityRepository - findAll")
@ActivityVisibilityData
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
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(activities.content())
                .as("When management reads activities, then all activities are returned")
                .extracting(Activity::number)
                .containsExactly(10L, 11L, 12L);
            softly.assertThat(activities.totalElements())
                .as("The total number of visible activities is correct")
                .isEqualTo(3);
        });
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
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(activities.content())
                .as("When a member reads activities, then all published activities are returned")
                .extracting(Activity::number)
                .containsExactly(10L, 11L);
            softly.assertThat(activities.totalElements())
                .as("The total number of visible activities is correct")
                .isEqualTo(2);
        });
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
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(activities.content())
                .as("When a public reader lists activities, then private and draft activities are excluded")
                .singleElement()
                .extracting(Activity::number)
                .isEqualTo(10L);
            softly.assertThat(activities.totalElements())
                .as("The total number of visible activities is correct")
                .isEqualTo(1);
        });
    }

}
