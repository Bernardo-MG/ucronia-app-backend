
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.filter.PublicActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.activity.domain.repository.PublicActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.ActivityVisibilityData;
import com.bernardomg.association.calendar.activity.test.configuration.factory.PublicActivities;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaPublicActivityRepository - findAll")
@ActivityVisibilityData
class ITPublicActivityRepositoryFindAll {

    @Autowired
    private PublicActivityRepository repository;

    @Test
    @DisplayName("When a member filters by the start of the date range, then only matching published activities are returned")
    void testFindAll_From() {
        final Page<PublicActivity> activities;
        final PublicActivityFilter filter;

        // GIVEN
        filter = new PublicActivityFilter(Optional.of(Instant.parse("2020-02-02T00:00:00Z")), Optional.empty(),
            CalendarVisibility.MEMBERS);

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 10), Sorting.unsorted());

        // THEN
        Assertions.assertThat(activities.content())
            .as("Only the members activity matches the date filter and visibility")
            .singleElement()
            .usingRecursiveComparison()
            .isEqualTo(PublicActivities.membersActivity());
    }

    @Test
    @DisplayName("When a member reads activities, then all published activities are returned")
    void testFindAll_Members() {
        final Page<PublicActivity> activities;
        final PublicActivityFilter filter;

        // GIVEN
        filter = new PublicActivityFilter(Optional.empty(), Optional.empty(), CalendarVisibility.MEMBERS);

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 10), Sorting.unsorted());

        // THEN
        Assertions.assertThat(activities.content())
            .as("The published public and members-only activities are returned")
            .extracting(PublicActivity::number)
            .containsExactly(10L, 11L);
    }

    @Test
    @DisplayName("When a public reader lists activities, then private and draft activities are excluded")
    void testFindAll_Public() {
        final Page<PublicActivity> activities;
        final PublicActivityFilter filter;

        // GIVEN
        filter = new PublicActivityFilter(Optional.empty(), Optional.empty(), CalendarVisibility.PUBLIC);

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 10), Sorting.unsorted());

        // THEN
        Assertions.assertThat(activities.content())
            .as("Only the complete published public activity is returned")
            .singleElement()
            .usingRecursiveComparison()
            .isEqualTo(PublicActivities.publicActivity());
    }

    @Test
    @DisplayName("When a member reads the second page, then the second published activity is returned")
    void testFindAll_SecondPage() {
        final Page<PublicActivity> activities;
        final PublicActivityFilter filter;

        // GIVEN
        filter = new PublicActivityFilter(Optional.empty(), Optional.empty(), CalendarVisibility.MEMBERS);

        // WHEN
        activities = repository.findAll(filter, new Pagination(2, 1), Sorting.unsorted());

        // THEN
        Assertions.assertThat(activities.content())
            .as("The second page contains only the members activity")
            .singleElement()
            .usingRecursiveComparison()
            .isEqualTo(PublicActivities.membersActivity());
    }

}
