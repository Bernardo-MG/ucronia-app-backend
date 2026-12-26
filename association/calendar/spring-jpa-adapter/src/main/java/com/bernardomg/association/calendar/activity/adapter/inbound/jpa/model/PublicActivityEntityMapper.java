/**
 * The MIT License (MIT)
 * <p>
 * Copyright (c) 2022-2025 Bernardo Martínez Garrido
 * <p>
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * <p>
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * <p>
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.bernardomg.association.calendar.activity.adapter.inbound.jpa.model;

import java.util.Comparator;
import java.util.List;

import com.bernardomg.association.calendar.activity.domain.model.Activity.ActivityDate;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarDateEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarInfoEntity;

/**
 * Public activity repository mapper.
 */
public final class PublicActivityEntityMapper {

    public static final PublicActivity toDomain(final CalendarInfoEntity entity) {
        final List<ActivityDate> dates;

        dates = entity.getCalendarDates()
            .stream()
            .sorted(Comparator.comparing(CalendarDateEntity::getStart)
                .thenComparing(CalendarDateEntity::getEnd))
            .map(PublicActivityEntityMapper::toDomain)
            .toList();

        return new PublicActivity(entity.getNumber(), entity.getTitle(), entity.getDescription(), entity.getLocation(),
            entity.getImage(), dates, entity.getVisibility()
                .getName());
    }

    private static final ActivityDate toDomain(final CalendarDateEntity entity) {
        return new ActivityDate(entity.getStart(), entity.getEnd());
    }

    private PublicActivityEntityMapper() {
        super();
    }

}
