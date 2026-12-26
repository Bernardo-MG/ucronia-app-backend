
package com.bernardomg.association.calendar.activity.test.configuration.factory;

import java.time.temporal.ChronoUnit;
import java.util.List;

import com.bernardomg.association.calendar.activity.domain.model.Activity.ActivityDate;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.association.calendar.test.configuration.factory.CalendarDateConstants;

public final class PublicActivities {

    public static final PublicActivity membersActivity() {
        final ActivityDate date;

        date = new ActivityDate(CalendarDateConstants.START.plus(1L, ChronoUnit.DAYS),
            CalendarDateConstants.END.plus(1L, ChronoUnit.DAYS));

        return new PublicActivity(ActivityConstants.NEXT_NUMBER, ActivityConstants.MEMBERS_TITLE,
            ActivityConstants.DESCRIPTION, ActivityConstants.LOCATION, ActivityConstants.IMAGE, List.of(date),
            CalendarVisibility.MEMBERS);
    }

    public static final PublicActivity publicActivity() {
        final ActivityDate date;

        date = new ActivityDate(CalendarDateConstants.START, CalendarDateConstants.END);

        return new PublicActivity(ActivityConstants.NUMBER, ActivityConstants.PUBLIC_TITLE,
            ActivityConstants.DESCRIPTION, ActivityConstants.LOCATION, ActivityConstants.IMAGE, List.of(date),
            CalendarVisibility.PUBLIC);
    }

    private PublicActivities() {
        super();
    }

}
