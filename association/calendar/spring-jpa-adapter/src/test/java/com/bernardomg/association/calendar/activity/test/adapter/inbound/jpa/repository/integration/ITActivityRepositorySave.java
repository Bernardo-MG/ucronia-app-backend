
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.time.Month;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.exception.MissingActivityException;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.MultipleDayActivity;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.SingleDayActivity;
import com.bernardomg.association.calendar.activity.test.configuration.factory.Activities;
import com.bernardomg.association.calendar.activity.test.configuration.factory.ActivityConstants;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarDateEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarInfoEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarDateSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarInfoSpringRepository;
import com.bernardomg.association.calendar.game.domain.repository.ScheduledGameRepository;
import com.bernardomg.association.calendar.game.test.configuration.data.annotation.WeeklyScheduledGame;
import com.bernardomg.association.calendar.game.test.configuration.factory.ScheduledGameConstants;
import com.bernardomg.association.calendar.test.factory.CalendarDateEntities;
import com.bernardomg.association.calendar.test.factory.CalendarInfoEntities;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaActivityRepository - save")
class ITActivityRepositorySave {

    @Autowired
    private CalendarDateSpringRepository dateRepository;

    @Autowired
    private ActivityRepository           repository;

    @Autowired
    private ScheduledGameRepository      scheduledGameRepository;

    @Autowired
    private CalendarInfoSpringRepository springRepository;

    @Test
    @DisplayName("When adding dates, then new and unchanged dates are persisted")
    @SingleDayActivity
    void testSave_AddsDates() {
        final List<CalendarDateEntity> dates;

        // WHEN
        repository.save(Activities.multipleDay());

        // THEN
        dates = dateRepository.findAll();

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(dates)
                .as("When adding dates, then the new and unchanged dates are persisted")
                .usingRecursiveComparison()
                .ignoringFields("id", "audit", "calendarInfo")
                .ignoringCollectionOrder()
                .isEqualTo(CalendarDateEntities.multipleDays());
            softly.assertThat(dates)
                .as("When adding dates, then the unchanged date is retained")
                .anySatisfy(actual -> Assertions.assertThat(actual)
                    .as("The expected element is present")
                    .usingRecursiveComparison()
                    .ignoringFields("id", "audit", "calendarInfo")
                    .isEqualTo(CalendarDateEntities.valid()));
            softly.assertThat(dates)
                .as("When adding dates, then each date belongs to the activity")
                .extracting(date -> date.getCalendarInfo()
                    .getNumber())
                .containsOnly(ActivityConstants.NUMBER);
        });
    }

    @Test
    @DisplayName("When creating an activity, then each date belongs to the activity")
    void testSave_CreatesOwnedDates() {
        final Activity                 activity;
        final List<CalendarDateEntity> dates;

        // WHEN
        activity = repository.save(Activities.multipleDay());

        // THEN
        dates = dateRepository.findAll();

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(dates)
                .as("When creating an activity, then each date belongs to the activity")
                .usingRecursiveComparison()
                .ignoringFields("id", "audit", "calendarInfo")
                .ignoringCollectionOrder()
                .isEqualTo(CalendarDateEntities.multipleDays());
            softly.assertThat(dates)
                .as("When creating an activity, then each date belongs to the new activity")
                .extracting(date -> date.getCalendarInfo()
                    .getNumber())
                .containsOnly(activity.number());
        });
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
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number", "calendarDates.id", "calendarDates.calendarInfo", "calendarDates.audit",
                "types.id", "types.audit", "audit")
            .isEqualTo(CalendarInfoEntities.publishedWithMultipleDays());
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
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "number", "calendarDates.id", "calendarDates.calendarInfo", "calendarDates.audit",
                "types.id", "types.audit", "audit")
            .isEqualTo(CalendarInfoEntities.published());
    }

    @Test
    @DisplayName("When removing dates, then the orphan rows are deleted and the unchanged date is retained")
    @MultipleDayActivity
    void testSave_RemovesOrphans() {
        final List<CalendarDateEntity> dates;

        // WHEN
        repository.save(Activities.singleDay());

        // THEN
        dates = dateRepository.findAll();

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(dates)
                .as("When removing dates, then orphan dates are deleted and the unchanged date is retained")
                .singleElement()
                .usingRecursiveComparison()
                .ignoringFields("id", "audit", "calendarInfo")
                .isEqualTo(CalendarDateEntities.valid());
            softly.assertThat(dates)
                .as("When removing dates, then remaining dates still belong to the activity")
                .extracting(date -> date.getCalendarInfo()
                    .getNumber())
                .containsOnly(ActivityConstants.NUMBER);
        });
    }

    @Test
    @DisplayName("When changing only the title, then date IDs and audit information are retained")
    @SingleDayActivity
    void testSave_RetainsUnchangedDates() {
        final List<CalendarDateEntity> dates;
        final CalendarDateEntity       existing;
        final Long                     dateId;
        final Instant                  createdAt;

        // GIVEN
        existing = dateRepository.findAll()
            .getFirst();
        dateId = existing.getId();
        createdAt = existing.getAudit()
            .getCreatedAt();

        // WHEN
        repository.save(Activities.titleChange());

        // THEN
        dates = dateRepository.findAll();

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(dates)
                .as("When changing only the title, then date IDs and audit information are retained")
                .singleElement()
                .usingRecursiveComparison()
                .ignoringFields("id", "audit", "calendarInfo")
                .isEqualTo(CalendarDateEntities.valid());
            softly.assertThat(dates)
                .as("The unchanged date retains its identifier")
                .singleElement()
                .extracting(CalendarDateEntity::getId)
                .isEqualTo(dateId);
            softly.assertThat(dates)
                .as("The unchanged date retains its creation timestamp")
                .singleElement()
                .extracting(date -> date.getAudit()
                    .getCreatedAt())
                .isEqualTo(createdAt);
            softly.assertThat(dates)
                .as("When changing only the title, then dates remain associated with the activity")
                .extracting(date -> date.getCalendarInfo()
                    .getNumber())
                .containsOnly(ActivityConstants.NUMBER);
        });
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
    @DisplayName("When saving an activity with a scheduled game's number, then the save is rejected")
    @WeeklyScheduledGame
    void testSave_ScheduledGame() {
        final ThrowingCallable action;
        final Activity         activity;

        // GIVEN
        activity = Activities.forNumberAndMonth(ScheduledGameConstants.NUMBER, Month.JANUARY);

        // WHEN
        action = () -> repository.save(activity);

        // THEN
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThatCode(action)
                .as("When saving an activity with a scheduled game's number, then the save is rejected")
                .isInstanceOf(MissingActivityException.class);
            softly.assertThat(scheduledGameRepository.exists(ScheduledGameConstants.NUMBER))
                .as("When saving an activity with a scheduled game's number, then the game is retained")
                .isTrue();
        });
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

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(activities)
                .as("The updated activity data is persisted")
                .singleElement()
                .usingRecursiveComparison()
                .ignoringFields("id", "number", "calendarDates.id", "calendarDates.calendarInfo", "calendarDates.audit",
                    "types.id", "types.audit", "audit", "visibility")
                .isEqualTo(CalendarInfoEntities.titleChangePublished());
            softly.assertThat(activities)
                .as("The requested activity visibility is persisted")
                .singleElement()
                .extracting(entity -> entity.getVisibility()
                    .getName())
                .isEqualTo(activity.visibility());
        });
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
