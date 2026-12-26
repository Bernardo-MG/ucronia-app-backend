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

package com.bernardomg.association.calendar.activity.adapter.inbound.jpa.repository;

import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.bernardomg.association.calendar.activity.adapter.inbound.jpa.model.PublicActivityEntityMapper;
import com.bernardomg.association.calendar.activity.adapter.inbound.jpa.specification.ActivitySpecifications;
import com.bernardomg.association.calendar.activity.domain.filter.PublicActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.activity.domain.repository.PublicActivityRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarInfoEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarInfoSpringRepository;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.pagination.springframework.SpringPagination;

import jakarta.transaction.Transactional;

@Transactional
public final class JpaPublicActivityRepository implements PublicActivityRepository {

    /**
     * Logger for the class.
     */
    private static final Logger                log = LoggerFactory.getLogger(JpaPublicActivityRepository.class);

    private final CalendarInfoSpringRepository calendarInfoSpringRepository;

    public JpaPublicActivityRepository(final CalendarInfoSpringRepository calendarInfoSpringRepo) {
        super();

        calendarInfoSpringRepository = Objects.requireNonNull(calendarInfoSpringRepo);
    }

    @Override
    public final Page<PublicActivity> findAll(final PublicActivityFilter filter, final Pagination pagination,
            final Sorting sorting) {
        final org.springframework.data.domain.Page<CalendarInfoEntity> page;
        final org.springframework.data.domain.Page<PublicActivity>     read;
        final Pageable                                                 pageable;
        final Specification<CalendarInfoEntity>                        spec;

        log.debug("Finding activities with filter {}, pagination {} and sorting {}", filter, pagination, sorting);

        pageable = stableSort(SpringPagination.toPageable(pagination, sorting));
        spec = ActivitySpecifications.filter(filter);
        if (sorting.properties()
            .isEmpty()) {
            page = calendarInfoSpringRepository.findAll(spec.and(ActivitySpecifications.orderByFirstDate()), pageable);
        } else {
            page = calendarInfoSpringRepository.findAll(spec, pageable);
        }
        read = page.map(PublicActivityEntityMapper::toDomain);

        log.debug("Found activities {}", read);

        return SpringPagination.toPage(read);
    }

    @Override
    public final Optional<PublicActivity> findOne(final Long number, final CalendarVisibility visibility) {
        final Optional<PublicActivity>          activity;
        final Specification<CalendarInfoEntity> spec;

        log.debug("Finding activity with number {} and visibility {}", number, visibility);

        spec = ActivitySpecifications.number(number)
            .and(ActivitySpecifications.access(visibility));
        activity = calendarInfoSpringRepository.findOne(spec)
            .map(PublicActivityEntityMapper::toDomain);

        log.debug("Found activity with number {} and visibility {}: {}", number, visibility, activity);

        return activity;
    }

    private final Pageable stableSort(final Pageable pageable) {
        final Pageable result;
        final Sort     sort;

        sort = pageable.getSort();
        if (sort.isUnsorted() || (sort.getOrderFor("number") != null)) {
            result = pageable;
        } else {
            result = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort.and(Sort.by("number")));
        }

        return result;
    }

}
