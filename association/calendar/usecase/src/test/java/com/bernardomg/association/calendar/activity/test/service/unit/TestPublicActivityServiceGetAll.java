
package com.bernardomg.association.calendar.activity.test.service.unit;

import static org.mockito.BDDMockito.given;

import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.calendar.activity.domain.filter.PublicActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.activity.domain.repository.PublicActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.factory.PublicActivities;
import com.bernardomg.association.calendar.activity.usecase.service.DefaultPublicActivityService;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultPublicActivityService - getAll")
class TestPublicActivityServiceGetAll {

    @Mock
    private PublicActivityRepository     publicActivityRepository;

    @InjectMocks
    private DefaultPublicActivityService service;

    @Test
    @DisplayName("When there is data, then it is returned")
    void testGetAll() {
        final Page<PublicActivity> activities;
        final Page<PublicActivity> existing;
        final Pagination           pagination;
        final Sorting              sorting;
        final PublicActivityFilter filter;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        filter = new PublicActivityFilter(Optional.empty(), Optional.empty(), CalendarVisibility.PUBLIC);

        existing = new Page<>(List.of(PublicActivities.publicActivity()), 0, 0, 0, 0, 0, false, false, sorting);
        given(publicActivityRepository.findAll(filter, pagination, sorting)).willReturn(existing);

        // WHEN
        activities = service.getAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(activities.content())
            .as("The page contains only the public activity")
            .singleElement()
            .usingRecursiveComparison()
            .isEqualTo(PublicActivities.publicActivity());
    }

    @Test
    @DisplayName("When there is no data, then nothing is returned")
    void testGetAll_NoData() {
        final Page<PublicActivity> activities;
        final Page<PublicActivity> existing;
        final Pagination           pagination;
        final Sorting              sorting;
        final PublicActivityFilter filter;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        filter = new PublicActivityFilter(Optional.empty(), Optional.empty(), CalendarVisibility.PUBLIC);

        existing = new Page<>(List.of(), 0, 0, 0, 0, 0, false, false, sorting);
        given(publicActivityRepository.findAll(filter, pagination, sorting)).willReturn(existing);

        // WHEN
        activities = service.getAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(activities.content())
            .as("The page contains no public activities")
            .isEmpty();
    }

}
