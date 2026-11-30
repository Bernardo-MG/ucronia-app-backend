
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.time.Month;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.exception.MissingActivityException;
import com.bernardomg.association.calendar.activity.domain.filter.ActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.factory.Activities;
import com.bernardomg.association.calendar.game.domain.repository.ScheduledGameRepository;
import com.bernardomg.association.calendar.game.test.configuration.data.annotation.WeeklyScheduledGame;
import com.bernardomg.association.calendar.game.test.configuration.factory.ScheduledGameConstants;
import com.bernardomg.association.calendar.test.configuration.factory.CalendarDateConstants;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("ActivityRepository - isolation from scheduled games")
@WeeklyScheduledGame
class ITActivityRepositoryIsolation {

    @Autowired
    private ActivityRepository      repository;

    @Autowired
    private ScheduledGameRepository scheduledGameRepository;

    @Test
    @DisplayName("When deleting a scheduled game as an activity, then the game is retained")
    void testDelete_ScheduledGame() {
        // WHEN
        repository.delete(ScheduledGameConstants.NUMBER);

        // THEN
        Assertions.assertThat(scheduledGameRepository.exists(ScheduledGameConstants.NUMBER))
            .isTrue();
    }

    @Test
    @DisplayName("When checking whether a scheduled game exists as an activity, then it is not found")
    void testExists_ScheduledGame() {
        final Boolean exists;

        // WHEN
        exists = repository.exists(ScheduledGameConstants.NUMBER);

        // THEN
        Assertions.assertThat(exists)
            .isFalse();
    }

    @Test
    @DisplayName("When listing activities without filters, then scheduled games are excluded from content and count")
    void testFindAll_ScheduledGame() {
        final Page<Activity> activities;
        final Activity       activity;
        final ActivityFilter filter;

        // GIVEN
        activity = repository.save(Activities.forNumberAndMonth(11L, Month.JANUARY));
        repository.save(Activities.forNumberAndMonth(12L, Month.JANUARY));
        filter = new ActivityFilter(Optional.empty(), Optional.empty());

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 1), Sorting.unsorted());

        // THEN
        Assertions.assertThat(activities.content())
            .extracting(Activity::number)
            .containsExactly(activity.number());
        Assertions.assertThat(activities.totalElements())
            .isEqualTo(2);
    }

    @Test
    @DisplayName("When filtering past activities, then scheduled games without dates are excluded")
    void testFindAll_ScheduledGame_Filtered() {
        final Page<Activity> activities;
        final Activity       activity;
        final ActivityFilter filter;

        // GIVEN
        activity = repository.save(Activities.forNumberAndMonth(11L, Month.JANUARY));
        filter = new ActivityFilter(Optional.empty(), Optional.of(CalendarDateConstants.END));

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 10), Sorting.unsorted());

        // THEN
        Assertions.assertThat(activities.content())
            .extracting(Activity::number)
            .containsExactly(activity.number());
    }

    @Test
    @DisplayName("When filtering and sorting activities, then scheduled games are excluded")
    void testFindAll_ScheduledGame_FilteredSorted() {
        final Page<Activity> activities;
        final Activity       activity;
        final ActivityFilter filter;
        final Sorting        sorting;

        // GIVEN
        activity = repository.save(Activities.forNumberAndMonth(11L, Month.JANUARY));
        filter = new ActivityFilter(Optional.empty(), Optional.of(CalendarDateConstants.END));
        sorting = new Sorting(List.of(new Sorting.Property("number", Sorting.Direction.ASC)));

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 10), sorting);

        // THEN
        Assertions.assertThat(activities.content())
            .extracting(Activity::number)
            .containsExactly(activity.number());
    }

    @Test
    @DisplayName("When sorting activities explicitly, then scheduled games are excluded")
    void testFindAll_ScheduledGame_Sorted() {
        final Page<Activity> activities;
        final Activity       activity;
        final ActivityFilter filter;
        final Sorting        sorting;

        // GIVEN
        activity = repository.save(Activities.forNumberAndMonth(11L, Month.JANUARY));
        filter = new ActivityFilter(Optional.empty(), Optional.empty());
        sorting = new Sorting(List.of(new Sorting.Property("number", Sorting.Direction.ASC)));

        // WHEN
        activities = repository.findAll(filter, new Pagination(1, 10), sorting);

        // THEN
        Assertions.assertThat(activities.content())
            .extracting(Activity::number)
            .containsExactly(activity.number());
    }

    @Test
    @DisplayName("When reading a scheduled game as an activity, then nothing is returned")
    void testFindOne_ScheduledGame() {
        final Optional<Activity> activity;

        // WHEN
        activity = repository.findOne(ScheduledGameConstants.NUMBER);

        // WHEN / THEN
        Assertions.assertThat(activity)
            .isEmpty();
    }

    @Test
    @DisplayName("When saving an activity with a scheduled game's number, then the save is rejected")
    void testSave_ScheduledGame() {
        final Activity activity;

        // GIVEN
        activity = Activities.forNumberAndMonth(ScheduledGameConstants.NUMBER, Month.JANUARY);

        // WHEN / THEN
        Assertions.assertThatThrownBy(() -> repository.save(activity))
            .isInstanceOf(MissingActivityException.class);
        Assertions.assertThat(scheduledGameRepository.exists(ScheduledGameConstants.NUMBER))
            .isTrue();
    }

}
