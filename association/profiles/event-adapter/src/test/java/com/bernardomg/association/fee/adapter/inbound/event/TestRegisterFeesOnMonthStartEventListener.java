
package com.bernardomg.association.fee.adapter.inbound.event;

import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.fee.usecase.service.FeeMaintenanceService;
import com.bernardomg.schedule.event.MonthStartEvent;

@DisplayName("RegisterFeesOnMonthStartEventListener - handle")
@ExtendWith(MockitoExtension.class)
class TestRegisterFeesOnMonthStartEventListener {

    @Mock
    private FeeMaintenanceService service;

    @Test
    @DisplayName("When a summer month starts, then fees are registered at local midnight")
    void testHandle_Summer() {
        final MonthStartEvent                       event;
        final RegisterFeesOnMonthStartEventListener listener;

        // GIVEN
        event = new MonthStartEvent("com.bernardomg.ucronia", YearMonth.of(2026, 7));
        listener = new RegisterFeesOnMonthStartEventListener(service, ZoneId.of("Europe/Madrid"));

        // WHEN
        listener.handle(event);

        // THEN
        verify(service).registerMonthFees(Instant.parse("2026-06-30T22:00:00Z"));
    }

    @Test
    @DisplayName("When the configured zone is UTC, then fees are registered at UTC midnight")
    void testHandle_Utc() {
        final MonthStartEvent                       event;
        final RegisterFeesOnMonthStartEventListener listener;

        // GIVEN
        event = new MonthStartEvent("com.bernardomg.ucronia", YearMonth.of(2026, 12));
        listener = new RegisterFeesOnMonthStartEventListener(service, ZoneId.of("UTC"));

        // WHEN
        listener.handle(event);

        // THEN
        verify(service).registerMonthFees(Instant.parse("2026-12-01T00:00:00Z"));
    }

    @Test
    @DisplayName("When a winter month starts, then fees are registered at local midnight")
    void testHandle_Winter() {
        final MonthStartEvent                       event;
        final RegisterFeesOnMonthStartEventListener listener;

        // GIVEN
        event = new MonthStartEvent("com.bernardomg.ucronia", YearMonth.of(2026, 12));
        listener = new RegisterFeesOnMonthStartEventListener(service, ZoneId.of("Europe/Madrid"));

        // WHEN
        listener.handle(event);

        // THEN
        verify(service).registerMonthFees(Instant.parse("2026-11-30T23:00:00Z"));
    }

}
