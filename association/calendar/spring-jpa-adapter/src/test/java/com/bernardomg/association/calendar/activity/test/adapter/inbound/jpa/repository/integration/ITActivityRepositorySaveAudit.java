
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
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
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarInfoEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarInfoSpringRepository;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaActivityRepository - save")
class ITActivityRepositorySaveAudit {

    @Autowired
    private ActivityRepository           repository;

    @Autowired
    private CalendarInfoSpringRepository springRepository;

    @Test
    @DisplayName("When an activity is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final Activity activity;
        final Activity saved;

        // GIVEN
        activity = Activities.singleDay();

        // WHEN
        saved = repository.save(activity);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When an activity is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final Activity activity;

        // GIVEN
        activity = Activities.singleDay();

        // WHEN
        repository.save(activity);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new activity has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the activity title changes, then the original creation timestamp is preserved in the database")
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
            .as("When the activity title changes, then the original creation timestamp is preserved in the database")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the activity title changes, then the original creation timestamp is returned")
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
            .as("When the activity title changes, then the original creation timestamp is returned")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the activity title changes, then the update timestamp is recorded")
    @SingleDayActivity
    void testSave_Existing_UpdateAudit() {
        final Activity activity;

        // GIVEN
        activity = Activities.titleChange();

        // WHEN
        repository.save(activity);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
