
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Collection;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.SingleDayActivity;
import com.bernardomg.association.calendar.activity.test.configuration.factory.Activities;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarDateEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarInfoEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarInfoSpringRepository;
import com.bernardomg.association.calendar.test.factory.CalendarInfoEntities;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("ActivityRepository - save")
class ITActivityRepositorySave {

    @Autowired
    private ActivityRepository           repository;

    @Autowired
    private CalendarInfoSpringRepository springRepository;

    @Test
    @DisplayName("When updating, then the original creation timestamp is preserved in the database")
    @SingleDayActivity
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Activity                     activity;
        final CalendarInfoEntity           existing;
        final Instant                      createdAt;
        final Iterable<CalendarInfoEntity> activities;

        // GIVEN
        activity = Activities.titleChange();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(activity);

        // THEN
        activities = springRepository.findAll();

        Assertions.assertThat(activities)
            .as("When updating, then the original creation timestamp is preserved in the database")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When updating, then the original creation timestamp is returned")
    @SingleDayActivity
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Activity           activity;
        final CalendarInfoEntity existing;
        final Instant            createdAt;
        final Activity           saved;

        // GIVEN
        activity = Activities.titleChange();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(activity);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("When updating, then the original creation timestamp is returned")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When there is an activity with multiple days, then it is persisted")
    void testSave_MultipleDays_PersistedData() {
        final Iterable<CalendarInfoEntity> activities;
        final Activity                     activity;

        // GIVEN
        activity = Activities.multipleDay();

        // WHEN
        repository.save(activity);

        // THEN
        activities = springRepository.findAll();

        Assertions.assertThat(activities)
            .as("When there is an activity with multiple days, then it is persisted")
            .usingRecursiveFieldByFieldElementComparatorIgnoringFields("id", "number", "calendarDates.id", "types.id",
                "audit")
            .containsExactly(CalendarInfoEntities.publishedWithMultipleDays());
    }

    @Test
    @DisplayName("When there is an activity with multiple days, then it is returned")
    void testSave_MultipleDays_ReturnedData() {
        final Activity created;
        final Activity activity;

        // GIVEN
        activity = Activities.multipleDay();

        // WHEN
        created = repository.save(activity);

        // THEN
        Assertions.assertThat(created)
            .as("When there is an activity with multiple days, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(activity);
    }

    @Test
    @DisplayName("When there is a valid activity, then it is persisted")
    void testSave_PersistedData() {
        final Iterable<CalendarInfoEntity> activities;
        final Activity                     activity;

        // GIVEN
        activity = Activities.singleDay();

        // WHEN
        repository.save(activity);

        // THEN
        activities = springRepository.findAll();

        Assertions.assertThat(activities)
            .as("When there is a valid activity, then it is persisted")
            .usingRecursiveFieldByFieldElementComparatorIgnoringFields("id", "number", "calendarDates.id", "types.id",
                "audit")
            .containsExactly(CalendarInfoEntities.published());
    }

    @Test
    @DisplayName("When there is a valid activity, then it is returned")
    void testSave_ReturnedData() {
        final Activity created;
        final Activity activity;

        // GIVEN
        activity = Activities.singleDay();

        // WHEN
        created = repository.save(activity);

        // THEN
        Assertions.assertThat(created)
            .as("When there is a valid activity, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(Activities.singleDay());
    }

    @Test
    @DisplayName("When changing the title, then the data is persisted")
    @SingleDayActivity
    void testSave_TitleChange_PersistedData() {
        final Iterable<CalendarInfoEntity> activities;
        final Activity                     activity;

        // GIVEN
        activity = Activities.titleChange();

        // WHEN
        repository.save(activity);

        // THEN
        activities = springRepository.findAll();

        Assertions.assertThat(activities)
            .as("When changing the title, then the data is persisted")
            .usingRecursiveFieldByFieldElementComparatorIgnoringFields("id", "number", "calendarDates.id", "types.id",
                "audit")
            .containsExactly(CalendarInfoEntities.titleChangePublished());
    }

    @Test
    @DisplayName("When updating the activity title, then an unchanged date keeps its identity")
    @SingleDayActivity
    void testSave_TitleChange_RetainsDate() {
        final Activity                       activity;
        final CalendarInfoEntity             existing;
        final Long                           dateId;
        final CalendarInfoEntity             saved;
        final Collection<CalendarDateEntity> dates;

        // GIVEN
        activity = Activities.titleChange();
        existing = springRepository.findAll()
            .iterator()
            .next();
        dateId = existing.getCalendarDates()
            .iterator()
            .next()
            .getId();

        // WHEN
        repository.save(activity);

        // THEN
        saved = springRepository.findAll()
            .iterator()
            .next();
        dates = saved.getCalendarDates();

        Assertions.assertThat(dates)
            .as("When updating the activity title, then an unchanged date keeps its identity")
            .singleElement()
            .extracting(CalendarDateEntity::getId)
            .isEqualTo(dateId);
    }

    @Test
    @DisplayName("When changing the title, then the data is returned")
    @SingleDayActivity
    void testSave_TitleChange_ReturnedData() {
        final Activity created;
        final Activity activity;

        // GIVEN
        activity = Activities.titleChange();

        // WHEN
        created = repository.save(activity);

        // THEN
        Assertions.assertThat(created)
            .as("When changing the title, then the data is returned")
            .usingRecursiveComparison()
            .ignoringFields("number", "audit")
            .isEqualTo(Activities.titleChange());
    }

}
