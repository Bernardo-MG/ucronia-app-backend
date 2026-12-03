
package com.bernardomg.association.calendar.test.factory;

import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarVisibilityEntity;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;

public final class CalendarVisibilityEntities {

    public static final CalendarVisibilityEntity members() {
        final CalendarVisibilityEntity entity;

        entity = new CalendarVisibilityEntity();
        entity.setId(2L);
        entity.setName(CalendarVisibility.MEMBERS);
        return entity;
    }

    public static final CalendarVisibilityEntity publicVisibility() {
        final CalendarVisibilityEntity entity;

        entity = new CalendarVisibilityEntity();
        entity.setId(1L);
        entity.setName(CalendarVisibility.PUBLIC);
        return entity;
    }

    private CalendarVisibilityEntities() {
        super();
    }

}
