
package com.bernardomg.association.calendar.activity.usecase.service;

import java.util.Optional;

import com.bernardomg.association.calendar.domain.model.CalendarVisibility;

public interface ActivityReadAccessProvider {

    public Optional<CalendarVisibility> getReadAccess();

}
