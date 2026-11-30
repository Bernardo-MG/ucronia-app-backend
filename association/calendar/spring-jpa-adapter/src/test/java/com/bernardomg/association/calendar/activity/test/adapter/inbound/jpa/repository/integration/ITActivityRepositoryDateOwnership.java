
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Sort;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.MultipleDayActivity;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.SingleDayActivity;
import com.bernardomg.association.calendar.activity.test.configuration.factory.Activities;
import com.bernardomg.association.calendar.activity.test.configuration.factory.ActivityConstants;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarDateEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarDateSpringRepository;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.test.annotation.IntegrationTest;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("ActivityRepository - date ownership")
class ITActivityRepositoryDateOwnership {

    private static Tuple dateData(final CalendarDateEntity date) {
        final AuditMetadata audit;

        audit = date.getAudit();
        if (audit == null) {
            return Tuple.tuple(date.getId(), date.getStart(), date.getEnd(), null, null, null, null);
        }
        return Tuple.tuple(date.getId(), date.getStart(), date.getEnd(), audit.getCreatedAt(), audit.getCreatedById(),
            audit.getUpdatedAt(), audit.getUpdatedById());
    }

    @Autowired
    private CalendarDateSpringRepository dateRepository;

    @PersistenceContext
    private EntityManager                entityManager;

    @Autowired
    private ActivityRepository           repository;

    @Test
    @DisplayName("When deleting an activity, then its dates are also deleted")
    @MultipleDayActivity
    void testDelete_RemovesDates() {
        // WHEN
        repository.delete(ActivityConstants.NUMBER);
        dateRepository.flush();

        // THEN
        Assertions.assertThat(dateRepository.count())
            .as("dates")
            .isZero();
    }

    @Test
    @DisplayName("When adding dates, then the unchanged date is retained")
    @SingleDayActivity
    void testSave_AddsDates() {
        final List<CalendarDateEntity> dates;
        final Tuple                    original;

        // GIVEN
        dates = dateRepository.findAll();
        Assertions.assertThat(dates)
            .hasSize(1);
        original = dateData(dates.getFirst());

        // WHEN
        repository.save(Activities.multipleDay());
        dateRepository.flush();
        entityManager.clear();

        // THEN
        Assertions.assertThat(dateRepository.findAll())
            .as("dates")
            .hasSize(5)
            .extracting(ITActivityRepositoryDateOwnership::dateData)
            .contains(original);
    }

    @Test
    @DisplayName("When creating an activity, then each date belongs to the activity")
    void testSave_CreatesOwnedDates() {
        final Activity activity;

        // WHEN
        activity = repository.save(Activities.multipleDay());
        dateRepository.flush();
        entityManager.clear();

        // THEN
        Assertions.assertThat(dateRepository.findAll())
            .as("dates")
            .hasSize(5)
            .extracting(date -> date.getCalendarInfo()
                .getNumber())
            .containsOnly(activity.number());
    }

    @Test
    @DisplayName("When removing dates, then the orphan rows are deleted and the unchanged date is retained")
    @MultipleDayActivity
    void testSave_RemovesOrphans() {
        final List<CalendarDateEntity> dates;
        final Tuple                    original;

        // GIVEN
        dates = dateRepository.findAll(Sort.by("start", "end"));
        Assertions.assertThat(dates)
            .hasSize(5);
        original = dateData(dates.getFirst());

        // WHEN
        repository.save(Activities.singleDay());
        dateRepository.flush();
        entityManager.clear();

        // THEN
        Assertions.assertThat(dateRepository.findAll())
            .as("dates")
            .extracting(ITActivityRepositoryDateOwnership::dateData)
            .containsExactly(original);
    }

    @Test
    @DisplayName("When changing only the title, then date IDs and audit information are retained")
    @SingleDayActivity
    void testSave_RetainsUnchangedDates() {
        final List<CalendarDateEntity> dates;
        final Tuple                    original;

        // GIVEN
        dates = dateRepository.findAll();
        Assertions.assertThat(dates)
            .hasSize(1);
        original = dateData(dates.getFirst());

        // WHEN
        repository.save(Activities.titleChange());
        dateRepository.flush();
        entityManager.clear();

        // THEN
        Assertions.assertThat(dateRepository.findAll())
            .as("dates")
            .extracting(ITActivityRepositoryDateOwnership::dateData)
            .containsExactly(original);
    }

}
