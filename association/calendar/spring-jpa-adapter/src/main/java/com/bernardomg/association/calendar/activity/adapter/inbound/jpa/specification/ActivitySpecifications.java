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

package com.bernardomg.association.calendar.activity.adapter.inbound.jpa.specification;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.domain.Specification;

import com.bernardomg.association.calendar.activity.domain.filter.ActivityFilter;
import com.bernardomg.association.calendar.activity.domain.filter.PublicActivityFilter;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarDateEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarInfoEntity;
import com.bernardomg.association.calendar.domain.model.CalendarStatus;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public final class ActivitySpecifications {

    public static final Specification<CalendarInfoEntity> access(final CalendarVisibility access) {
        return (root, query, cb) -> (switch (access) {
            case MEMBERS -> cb.equal(root.get("status")
                .get("name"), CalendarStatus.PUBLISHED);
            case PUBLIC -> cb.and(cb.equal(root.get("status")
                .get("name"), CalendarStatus.PUBLISHED), cb.equal(
                    root.get("visibility")
                        .get("name"),
                    CalendarVisibility.PUBLIC));
        });
    }

    public static final Specification<CalendarInfoEntity> filter(final ActivityFilter filter) {
        final Optional<Specification<CalendarInfoEntity>> fromSpec;
        final Optional<Specification<CalendarInfoEntity>> toSpec;

        fromSpec = filter.from()
            .map(ActivitySpecifications::endingOnOrAfter);
        toSpec = filter.to()
            .map(ActivitySpecifications::entirelyEndedBefore);

        return List.of(fromSpec, toSpec)
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .reduce(activity(), Specification::and);
    }

    public static final Specification<CalendarInfoEntity> filter(final PublicActivityFilter filter) {
        return filter(new ActivityFilter(filter.from(), filter.to())).and(access(filter.access()));
    }

    public static final Specification<CalendarInfoEntity> number(final long number) {
        return activity().and((root, query, cb) -> cb.equal(root.get("number"), number));
    }

    public static final Specification<CalendarInfoEntity> orderByFirstDate() {
        return (root, query, cb) -> {
            final Join<CalendarInfoEntity, CalendarDateEntity> dates;

            if (!Long.class.equals(query.getResultType()) && !Long.TYPE.equals(query.getResultType())) {
                dates = root.join("calendarDates", JoinType.LEFT);
                query.groupBy(root);
                query.orderBy(cb.asc(cb.least(dates.<Instant> get("start"))), cb.asc(root.get("number")));
            }

            return cb.conjunction();
        };
    }

    private static final Specification<CalendarInfoEntity> activity() {
        return (root, query, cb) -> cb.equal(root.type(), CalendarInfoEntity.class);
    }

    private static final Specification<CalendarInfoEntity> endingOnOrAfter(final Instant date) {
        return (root, query, cb) -> {
            final Join<CalendarInfoEntity, CalendarDateEntity> dates;
            final Root<CalendarInfoEntity>                     correlated;
            final Subquery<Long>                               subquery;

            subquery = query.subquery(Long.class);
            correlated = subquery.correlate(root);
            dates = correlated.join("calendarDates");
            subquery.select(cb.literal(1L))
                .where(cb.greaterThanOrEqualTo(dates.get("end"), date));

            return cb.exists(subquery);
        };
    }

    private static final Specification<CalendarInfoEntity> entirelyEndedBefore(final Instant date) {
        return (root, query, cb) -> {
            final Join<CalendarInfoEntity, CalendarDateEntity> dates;
            final Root<CalendarInfoEntity>                     correlated;
            final Subquery<Long>                               subquery;

            subquery = query.subquery(Long.class);
            correlated = subquery.correlate(root);
            dates = correlated.join("calendarDates");
            subquery.select(cb.literal(1L))
                .where(cb.greaterThanOrEqualTo(dates.get("end"), date));

            return cb.not(cb.exists(subquery));
        };
    }

    private ActivitySpecifications() {
        super();
    }

}
