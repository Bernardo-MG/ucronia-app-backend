
package com.bernardomg.association.calendar.test.factory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarDateEntity;
import com.bernardomg.association.calendar.test.configuration.factory.CalendarDateConstants;

public final class CalendarDateEntities {

    public static final CalendarDateEntity date(final Instant start, final Instant end) {
        final CalendarDateEntity entity;

        entity = new CalendarDateEntity();
        entity.setStart(start);
        entity.setEnd(end);
        return entity;
    }

    public static final List<CalendarDateEntity> multipleDays() {
        return List.of(valid(),
            date(CalendarDateConstants.START.plus(1L, ChronoUnit.DAYS),
                CalendarDateConstants.END.plus(1L, ChronoUnit.DAYS)),
            date(CalendarDateConstants.START.plus(2L, ChronoUnit.DAYS),
                CalendarDateConstants.END.plus(2L, ChronoUnit.DAYS)),
            date(CalendarDateConstants.START.plus(3L, ChronoUnit.DAYS),
                CalendarDateConstants.END.plus(3L, ChronoUnit.DAYS)),
            date(CalendarDateConstants.START.plus(4L, ChronoUnit.DAYS),
                CalendarDateConstants.END.plus(4L, ChronoUnit.DAYS)));
    }

    public static final CalendarDateEntity valid() {
        final CalendarDateEntity entity;

        entity = new CalendarDateEntity();
        entity.setStart(CalendarDateConstants.START);
        entity.setEnd(CalendarDateConstants.END);
        return entity;
    }

    private CalendarDateEntities() {
        super();
    }

}
