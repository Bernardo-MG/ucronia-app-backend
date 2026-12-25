
package com.bernardomg.association.calendar.game.test.service.unit;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.calendar.domain.model.CalendarStatus;
import com.bernardomg.association.calendar.game.domain.exception.MissingScheduledGameException;
import com.bernardomg.association.calendar.game.domain.model.ScheduledGame;
import com.bernardomg.association.calendar.game.domain.repository.ScheduledGameRepository;
import com.bernardomg.association.calendar.game.test.configuration.factory.ScheduledGames;
import com.bernardomg.association.calendar.game.usecase.service.DefaultScheduledGameService;
import com.bernardomg.event.emitter.EventEmitter;
import com.bernardomg.validation.domain.model.FieldFailure;
import com.bernardomg.validation.test.assertion.ValidationAssertions;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultScheduledGameService - update")
class TestScheduledGameServiceUpdate {

    @Mock
    private EventEmitter                  eventEmitter;

    @Captor
    private ArgumentCaptor<ScheduledGame> scheduledGameCaptor;

    @Mock
    private ScheduledGameRepository       scheduledGameRepository;

    @InjectMocks
    private DefaultScheduledGameService   service;

    @ParameterizedTest(name = "Status: {0}")
    @EnumSource(CalendarStatus.class)
    @DisplayName("When a scheduled game is updated, then its existing status is preserved")
    void testUpdate_ExistingStatus_Preserved(final CalendarStatus status) {
        final ScheduledGame existing;
        final ScheduledGame scheduledGame;

        // GIVEN
        existing = ScheduledGames.forStatus(status);
        scheduledGame = ScheduledGames.titleChange()
            .draft();

        given(scheduledGameRepository.findOne(scheduledGame.number())).willReturn(Optional.of(existing));

        // WHEN
        service.update(scheduledGame);

        // THEN
        verify(scheduledGameRepository).save(scheduledGameCaptor.capture());

        Assertions.assertThat(scheduledGameCaptor.getValue())
            .as("The saved scheduled game retains its existing status")
            .extracting(ScheduledGame::status)
            .isEqualTo(status);
    }

    @Test
    @DisplayName("When negative max players is provided, then an exception is thrown")
    void testUpdate_NegativeMaxPlayers() {
        final ThrowingCallable action;
        final ScheduledGame    scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.negativeMaxPlayers();

        given(scheduledGameRepository.findOne(scheduledGame.number())).willReturn(Optional.of(ScheduledGames.draft()));

        // WHEN
        action = () -> service.update(scheduledGame);

        // THEN
        ValidationAssertions.assertThatFieldFails(action,
            new FieldFailure("negative", "maxPlayers", scheduledGame.maxPlayers()));
    }

    @Test
    @DisplayName("When negative recurrence is provided, then an exception is thrown")
    void testUpdate_NegativeRecurrence() {
        final ThrowingCallable action;
        final ScheduledGame    scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.negativeRecurrence();

        given(scheduledGameRepository.findOne(scheduledGame.number())).willReturn(Optional.of(ScheduledGames.draft()));

        // WHEN
        action = () -> service.update(scheduledGame);

        // THEN
        ValidationAssertions.assertThatFieldFails(action,
            new FieldFailure("negative", "recurrence.interval", scheduledGame.recurrence()
                .get()
                .interval()));
    }

    @Test
    @DisplayName("When there is a nonexistent entity, then an exception is thrown")
    void testUpdate_NotExisting_Exception() {
        final ScheduledGame    scheduledGame;
        final ThrowingCallable action;

        // GIVEN
        scheduledGame = ScheduledGames.weeklyOneshot();

        given(scheduledGameRepository.findOne(scheduledGame.number())).willReturn(Optional.empty());

        // WHEN
        action = () -> service.update(scheduledGame);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("When there is a nonexistent entity, then an exception is thrown")
            .isInstanceOf(MissingScheduledGameException.class);
    }

    @Test
    @DisplayName("When there is a valid scheduled game, then it is persisted")
    void testUpdate_PersistedData() {
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.weeklyOneshot();

        given(scheduledGameRepository.findOne(scheduledGame.number())).willReturn(Optional.of(ScheduledGames.draft()));

        // WHEN
        service.update(scheduledGame);

        // THEN
        verify(scheduledGameRepository).save(ScheduledGames.weeklyOneshot());
    }

    @Test
    @DisplayName("When a published scheduled game is edited, then the changes and published status are saved")
    void testUpdate_Published_PersistedData() {
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.titleChange()
            .draft();

        given(scheduledGameRepository.findOne(scheduledGame.number()))
            .willReturn(Optional.of(ScheduledGames.published()));

        // WHEN
        service.update(scheduledGame);

        // THEN
        verify(scheduledGameRepository).save(scheduledGameCaptor.capture());

        Assertions.assertThat(scheduledGameCaptor.getValue())
            .as("The saved scheduled game has the updated title and retains its published status")
            .isEqualTo(ScheduledGames.titleChange());
    }

    @Test
    @DisplayName("When a published scheduled game is edited, then the updated published game is returned")
    void testUpdate_Published_ReturnedData() {
        final ScheduledGame scheduledGame;
        final ScheduledGame updated;

        // GIVEN
        scheduledGame = ScheduledGames.titleChange()
            .draft();

        given(scheduledGameRepository.findOne(scheduledGame.number()))
            .willReturn(Optional.of(ScheduledGames.published()));
        given(scheduledGameRepository.save(ScheduledGames.titleChange())).willReturn(ScheduledGames.titleChange());

        // WHEN
        updated = service.update(scheduledGame);

        // THEN
        Assertions.assertThat(updated)
            .as("The returned scheduled game has the updated title and retains its published status")
            .isEqualTo(ScheduledGames.titleChange());
    }

    @Test
    @DisplayName("When there is a valid scheduled game, then it is returned")
    void testUpdate_ReturnedData() {
        final ScheduledGame scheduledGame;
        final ScheduledGame updated;

        // GIVEN
        scheduledGame = ScheduledGames.weeklyOneshot();

        given(scheduledGameRepository.save(scheduledGame)).willReturn(scheduledGame);
        given(scheduledGameRepository.findOne(scheduledGame.number())).willReturn(Optional.of(ScheduledGames.draft()));

        // WHEN
        updated = service.update(scheduledGame);

        // THEN
        Assertions.assertThat(updated)
            .as("When there is a valid scheduled game, then it is returned")
            .isEqualTo(ScheduledGames.weeklyOneshot());
    }

    @Test
    @DisplayName("When zero max players is provided, then an exception is thrown")
    void testUpdate_ZeroMaxPlayers() {
        final ThrowingCallable action;
        final ScheduledGame    scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.zeroMaxPlayers();

        given(scheduledGameRepository.findOne(scheduledGame.number())).willReturn(Optional.of(ScheduledGames.draft()));

        // WHEN
        action = () -> service.update(scheduledGame);

        // THEN
        ValidationAssertions.assertThatFieldFails(action,
            new FieldFailure("negative", "maxPlayers", scheduledGame.maxPlayers()));
    }

    @Test
    @DisplayName("When zero recurrence is provided, then it is persisted")
    void testUpdate_ZeroRecurrenceData() {
        final ScheduledGame scheduledGame;

        // GIVEN
        scheduledGame = ScheduledGames.zeroRecurrence();

        given(scheduledGameRepository.findOne(scheduledGame.number())).willReturn(Optional.of(ScheduledGames.draft()));

        // WHEN
        service.update(scheduledGame);

        // THEN
        verify(scheduledGameRepository).save(ScheduledGames.zeroRecurrence());
    }

}
