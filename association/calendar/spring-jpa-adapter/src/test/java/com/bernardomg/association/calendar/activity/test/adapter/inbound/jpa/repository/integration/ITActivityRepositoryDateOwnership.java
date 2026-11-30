
package com.bernardomg.association.calendar.activity.test.adapter.inbound.jpa.repository.integration;

import java.util.List;
import java.util.Map;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import com.bernardomg.association.calendar.TestApplication;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.MultipleDayActivity;
import com.bernardomg.association.calendar.activity.test.configuration.data.annotation.SingleDayActivity;
import com.bernardomg.association.calendar.activity.test.configuration.factory.Activities;
import com.bernardomg.association.calendar.activity.test.configuration.factory.ActivityConstants;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarInfoSpringRepository;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("ActivityRepository - date ownership")
class ITActivityRepositoryDateOwnership {

    @Autowired
    private JdbcTemplate                 jdbcTemplate;

    @Autowired
    private ActivityRepository           repository;

    @Autowired
    private CalendarInfoSpringRepository springRepository;

    private List<Map<String, Object>> readDates(final long number) {
        return jdbcTemplate.queryForList("""
                SELECT date.id, date.start_date, date.end_date, date.created_at, date.created_by,
                       date.updated_at, date.updated_by
                FROM calendar.calendar_dates date
                JOIN calendar.calendar_info info ON info.id = date.calendar_info_id
                WHERE info.number = ?
                ORDER BY date.start_date, date.end_date
                """, number);
    }

    @Test
    @DisplayName("When deleting an activity, then its dates are also deleted")
    @MultipleDayActivity
    void testDelete_RemovesDates() {
        // WHEN
        repository.delete(ActivityConstants.NUMBER);
        springRepository.flush();

        // THEN
        Assertions.assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM calendar.calendar_dates", Long.class))
            .isZero();
    }

    @Test
    @DisplayName("When adding dates, then the unchanged date is retained")
    @SingleDayActivity
    void testSave_AddsDates() {
        final List<Map<String, Object>> dates;

        // GIVEN
        dates = readDates(ActivityConstants.NUMBER);
        Assertions.assertThat(dates)
            .hasSize(1);

        // WHEN
        repository.save(Activities.multipleDay());
        springRepository.flush();

        // THEN
        Assertions.assertThat(readDates(ActivityConstants.NUMBER))
            .hasSize(5)
            .containsAll(dates);
    }

    @Test
    @DisplayName("When creating an activity, then each date belongs to the activity")
    void testSave_CreatesOwnedDates() {
        final Activity activity;

        // WHEN
        activity = repository.save(Activities.multipleDay());
        springRepository.flush();

        // THEN
        Assertions.assertThat(readDates(activity.number()))
            .hasSize(5);
    }

    @Test
    @DisplayName("When removing dates, then the orphan rows are deleted and the unchanged date is retained")
    @MultipleDayActivity
    void testSave_RemovesOrphans() {
        final List<Map<String, Object>> dates;

        // GIVEN
        dates = readDates(ActivityConstants.NUMBER);
        Assertions.assertThat(dates)
            .hasSize(5);

        // WHEN
        repository.save(Activities.singleDay());
        springRepository.flush();

        // THEN
        Assertions.assertThat(readDates(ActivityConstants.NUMBER))
            .containsExactly(dates.getFirst());
        Assertions.assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM calendar.calendar_dates", Long.class))
            .isEqualTo(1L);
    }

    @Test
    @DisplayName("When changing only the title, then date IDs and audit information are retained")
    @SingleDayActivity
    void testSave_RetainsUnchangedDates() {
        final List<Map<String, Object>> dates;

        // GIVEN
        dates = readDates(ActivityConstants.NUMBER);
        Assertions.assertThat(dates)
            .hasSize(1);

        // WHEN
        repository.save(Activities.titleChange());
        springRepository.flush();

        // THEN
        Assertions.assertThat(readDates(ActivityConstants.NUMBER))
            .containsExactlyElementsOf(dates);
    }

}
