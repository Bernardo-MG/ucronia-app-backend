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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.model.Activity.ActivityDate;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarDateEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarInfoEntity;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

/**
 * Activity repository mapper.
 */
public final class ActivityEntityMapper {

    public static final Activity toDomain(final CalendarInfoEntity entity) {
        final List<ActivityDate> dates;
        final AuditDetails       audit;

        dates = entity.getCalendarDates()
            .stream()
            .sorted(Comparator.comparing(CalendarDateEntity::getStart)
                .thenComparing(CalendarDateEntity::getEnd))
            .map(ActivityEntityMapper::toDomain)
            .toList();

        audit = toDomain(entity.getAudit());

        return new Activity(entity.getNumber(), entity.getTitle(), entity.getDescription(), entity.getLocation(),
            entity.getImage(), dates, entity.getVisibility()
                .getName(),
            audit);
    }

    public static final CalendarInfoEntity toEntity(final Activity activity) {
        final CalendarInfoEntity             entity;
        final Collection<CalendarDateEntity> dates;

        entity = new CalendarInfoEntity();
        entity.setNumber(activity.number());
        entity.setTitle(activity.title());
        entity.setDescription(activity.description());
        entity.setLocation(activity.location());
        entity.setImage(activity.image());

        dates = activity.dates()
            .stream()
            .map(date -> toEntity(entity, date))
            .collect(Collectors.toCollection(ArrayList::new));
        entity.setCalendarDates(dates);

        return entity;
    }

    public static final CalendarInfoEntity toEntity(final CalendarInfoEntity entity, final Activity activity) {
        final Collection<CalendarDateEntity> dates;

        entity.setTitle(activity.title());
        entity.setDescription(activity.description());
        entity.setLocation(activity.location());
        entity.setImage(activity.image());

        dates = activity.dates()
            .stream()
            .map(date -> toEntity(entity, date))
            .collect(Collectors.toCollection(ArrayList::new));
        entity.setCalendarDates(dates);

        return entity;
    }

    private static final AuditUser toAuditDomain(final AuditUserEntity user) {
        final AuditUser auditUser;

        if (user == null) {
            auditUser = null;
        } else {
            auditUser = new AuditUser(user.getEmail(), user.getUsername(), user.getName());
        }

        return auditUser;
    }

    private static final AuditDetails toDomain(final AuditMetadata audit) {
        final AuditDetails auditDetails;

        if (audit == null) {
            auditDetails = new AuditDetails();
        } else {
            auditDetails = new AuditDetails(audit.getCreatedAt(), toAuditDomain(audit.getCreatedBy()),
                audit.getUpdatedAt(), toAuditDomain(audit.getUpdatedBy()));
        }

        return auditDetails;
    }

    private static final ActivityDate toDomain(final CalendarDateEntity entity) {
        return new ActivityDate(entity.getStart(), entity.getEnd());
    }

    private static final CalendarDateEntity toEntity(final ActivityDate date) {
        final CalendarDateEntity entity;

        entity = new CalendarDateEntity();
        entity.setStart(date.start());
        entity.setEnd(date.end());

        return entity;
    }

    private static final CalendarDateEntity toEntity(final CalendarInfoEntity entity, final ActivityDate date) {
        final CalendarDateEntity result;

        if (entity.getCalendarDates() == null) {
            result = toEntity(date);
        } else {
            result = entity.getCalendarDates()
                .stream()
                .filter(existing -> existing.getStart()
                    .equals(date.start())
                        && existing.getEnd()
                            .equals(date.end()))
                .findFirst()
                .orElseGet(() -> toEntity(date));
        }

        return result;
    }

    private ActivityEntityMapper() {
        super();
    }

}
