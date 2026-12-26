
package com.bernardomg.association.calendar.activity.test.configuration.factory;

import java.time.Instant;
import java.util.List;

import com.bernardomg.association.calendar.activity.domain.model.Activity.ActivityDate;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.association.calendar.test.configuration.factory.CalendarDateConstants;

public final class PublicActivities {

    public static final PublicActivity membersActivity() {
        final ActivityDate date;

        // TODO: use constants
        date = new ActivityDate(Instant.parse("2020-02-02T14:00:00Z"), Instant.parse("2020-02-02T21:00:00Z"));

        return new PublicActivity(11L, "Members activity", ActivityConstants.DESCRIPTION, ActivityConstants.LOCATION,
            ActivityConstants.IMAGE, List.of(date), CalendarVisibility.MEMBERS);
    }

    public static final PublicActivity publicActivity() {
        final ActivityDate date;

        date = new ActivityDate(CalendarDateConstants.START, CalendarDateConstants.END);

        return new PublicActivity(ActivityConstants.NUMBER, ActivityConstants.TITLE, ActivityConstants.DESCRIPTION,
            ActivityConstants.LOCATION, ActivityConstants.IMAGE, List.of(date), CalendarVisibility.PUBLIC);
    }

    private PublicActivities() {
        super();
    }

}
