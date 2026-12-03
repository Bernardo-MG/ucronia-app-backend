
package com.bernardomg.association.calendar.activity.test.configuration.factory;

import java.util.Optional;

import com.bernardomg.association.calendar.activity.domain.filter.ActivityFilter;
import com.bernardomg.association.calendar.test.configuration.factory.CalendarDateConstants;

public final class ActivityFilters {

    public static final ActivityFilter empty() {
        return new ActivityFilter(Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static final ActivityFilter from() {
        return new ActivityFilter(Optional.of(CalendarDateConstants.FROM), Optional.empty(), Optional.empty());
    }

    public static final ActivityFilter range() {
        return new ActivityFilter(Optional.of(CalendarDateConstants.FROM), Optional.of(CalendarDateConstants.TO),
            Optional.empty());
    }

    public static final ActivityFilter to() {
        return new ActivityFilter(Optional.empty(), Optional.of(CalendarDateConstants.TO), Optional.empty());
    }

    public static final ActivityFilter toFrom() {
        return new ActivityFilter(Optional.empty(), Optional.of(CalendarDateConstants.FROM), Optional.empty());
    }

    private ActivityFilters() {
        super();
    }

}
