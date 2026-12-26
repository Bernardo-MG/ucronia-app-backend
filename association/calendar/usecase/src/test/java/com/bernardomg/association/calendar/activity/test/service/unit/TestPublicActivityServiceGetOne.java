
package com.bernardomg.association.calendar.activity.test.service.unit;

import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.calendar.activity.domain.exception.MissingActivityException;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.activity.domain.repository.PublicActivityRepository;
import com.bernardomg.association.calendar.activity.test.configuration.factory.ActivityConstants;
import com.bernardomg.association.calendar.activity.test.configuration.factory.PublicActivities;
import com.bernardomg.association.calendar.activity.usecase.service.DefaultPublicActivityService;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultPublicActivityService - getOne")
class TestPublicActivityServiceGetOne {

    @Mock
    private PublicActivityRepository     publicActivityRepository;

    @InjectMocks
    private DefaultPublicActivityService service;

    @Test
    @DisplayName("When there is data, then it is returned")
    void testGetOne() {
        final Optional<PublicActivity> activity;

        // GIVEN
        given(publicActivityRepository.findOne(ActivityConstants.NUMBER, CalendarVisibility.PUBLIC))
            .willReturn(Optional.of(PublicActivities.publicActivity()));

        // WHEN
        activity = service.getOne(ActivityConstants.NUMBER, CalendarVisibility.PUBLIC);

        // THEN
        Assertions.assertThat(activity)
            .as("When there is data, then it is returned")
            .contains(PublicActivities.publicActivity());
    }

    @Test
    @DisplayName("When there is no data, then an exception is thrown")
    void testGetOne_NoData() {
        final ThrowingCallable action;

        // GIVEN
        given(publicActivityRepository.findOne(ActivityConstants.NUMBER, CalendarVisibility.PUBLIC))
            .willReturn(Optional.empty());

        // WHEN
        action = () -> service.getOne(ActivityConstants.NUMBER, CalendarVisibility.PUBLIC);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("When there is no data, then an exception is thrown")
            .isInstanceOf(MissingActivityException.class);
    }

}
