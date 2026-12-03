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

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.bernardomg.association.calendar.activity.adapter.inbound.jpa.model.ActivityEntityConstants;
import com.bernardomg.association.calendar.activity.adapter.inbound.jpa.model.ActivityEntityMapper;
import com.bernardomg.association.calendar.activity.adapter.inbound.jpa.specification.ActivitySpecifications;
import com.bernardomg.association.calendar.activity.domain.exception.MissingActivityException;
import com.bernardomg.association.calendar.activity.domain.filter.ActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarInfoEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarStatusEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarTypeEntity;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarInfoSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarStatusSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarTypeSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarVisibilitySpringRepository;
import com.bernardomg.association.calendar.domain.exception.MissingCalendarStatusException;
import com.bernardomg.association.calendar.domain.exception.MissingCalendarTypeException;
import com.bernardomg.association.calendar.domain.model.CalendarStatus;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.pagination.springframework.SpringPagination;

import jakarta.transaction.Transactional;

@Transactional
public final class JpaActivityRepository implements ActivityRepository {

    /**
     * Logger for the class.
     */
    private static final Logger                      log = LoggerFactory.getLogger(JpaActivityRepository.class);

    private final CalendarInfoSpringRepository       calendarInfoSpringRepository;

    private final CalendarStatusSpringRepository     calendarStatusSpringRepository;

    private final CalendarTypeSpringRepository       calendarTypeSpringRepository;

    private final CalendarVisibilitySpringRepository calendarVisibilitySpringRepository;

    public JpaActivityRepository(final CalendarInfoSpringRepository calendarInfoSpringRepo,
            final CalendarTypeSpringRepository calendarTypeSpringRepo,
            final CalendarStatusSpringRepository calendarStatusSpringRepo,
            final CalendarVisibilitySpringRepository calendarVisibilitySpringRepo) {
        super();

        calendarInfoSpringRepository = Objects.requireNonNull(calendarInfoSpringRepo);
        calendarTypeSpringRepository = Objects.requireNonNull(calendarTypeSpringRepo);
        calendarStatusSpringRepository = Objects.requireNonNull(calendarStatusSpringRepo);
        calendarVisibilitySpringRepository = Objects.requireNonNull(calendarVisibilitySpringRepo);
    }

    @Override
    public final void delete(final long number) {
        final Optional<CalendarInfoEntity>      calendar;
        final Specification<CalendarInfoEntity> spec;

        log.debug("Deleting activity {}", number);

        spec = ActivitySpecifications.number(number);
        calendar = calendarInfoSpringRepository.findOne(spec);
        if (calendar.isPresent()) {
            calendarInfoSpringRepository.deleteById(calendar.get()
                .getId());

            log.debug("Deleted activity {}", number);
        } else {
            log.debug("Couldn't delete activity {} as it doesn't exist", number);
        }
    }

    @Override
    public final boolean exists(final long number) {
        final boolean                           exists;
        final Specification<CalendarInfoEntity> spec;

        log.debug("Checking if activity {} exists", number);

        spec = ActivitySpecifications.number(number);
        exists = calendarInfoSpringRepository.exists(spec);

        log.debug("Activity {} exists: {}", number, exists);

        return exists;
    }

    @Override
    public final Page<Activity> findAll(final ActivityFilter filter, final Pagination pagination,
            final Sorting sorting) {
        final org.springframework.data.domain.Page<CalendarInfoEntity> page;
        final org.springframework.data.domain.Page<Activity>           read;
        final Pageable                                                 pageable;
        final Specification<CalendarInfoEntity>                        spec;

        log.debug("Finding activities with filter {}, pagination {} and sorting {}", filter, pagination, sorting);

        pageable = SpringPagination.toPageable(pagination, sorting);
        spec = ActivitySpecifications.filter(filter);
        if (sorting.properties()
            .isEmpty()) {
            page = calendarInfoSpringRepository.findAll(spec.and(ActivitySpecifications.orderByFirstDate()), pageable);
        } else {
            page = calendarInfoSpringRepository.findAll(spec, pageable);
        }
        read = page.map(ActivityEntityMapper::toDomain);

        log.debug("Found activities {}", read);

        return SpringPagination.toPage(read);
    }

    @Override
    public final Optional<Activity> findOne(final Long number) {
        final Optional<Activity>                activity;
        final Specification<CalendarInfoEntity> spec;

        log.debug("Finding activity with number {}", number);

        spec = ActivitySpecifications.number(number);
        activity = calendarInfoSpringRepository.findOne(spec)
            .map(ActivityEntityMapper::toDomain);

        log.debug("Found activity with number {}: {}", number, activity);

        return activity;
    }

    @Override
    public final Optional<Activity> findOne(final Long number, final Optional<CalendarVisibility> visibility) {
        final Optional<Activity>                activity;
        final Specification<CalendarInfoEntity> spec;

        log.debug("Finding activity with number {} and visibility {}", number, visibility);

        spec = ActivitySpecifications.number(number)
            .and(ActivitySpecifications.access(visibility));
        activity = calendarInfoSpringRepository.findOne(spec)
            .map(ActivityEntityMapper::toDomain);

        log.debug("Found activity with number {} and visibility {}: {}", number, visibility, activity);

        return activity;
    }

    @Override
    public final Activity save(final Activity activity) {
        final Optional<CalendarInfoEntity>      existing;
        final CalendarInfoEntity                entity;
        final CalendarInfoEntity                mapped;
        final CalendarInfoEntity                created;
        final Activity                          saved;
        final Long                              number;
        final Specification<CalendarInfoEntity> spec;

        log.debug("Saving activity {}", activity);

        mapped = ActivityEntityMapper.toEntity(activity);

        spec = ActivitySpecifications.number(activity.number());
        existing = calendarInfoSpringRepository.findOne(spec);
        if (existing.isPresent()) {
            entity = existing.get();
            entity.setTitle(mapped.getTitle());
            entity.setDescription(mapped.getDescription());
            entity.setLocation(mapped.getLocation());
            entity.setImage(mapped.getImage());
            entity.setCalendarDates(mapped.getCalendarDates());
        } else if (calendarInfoSpringRepository.existsByNumber(activity.number())) {
            throw new MissingActivityException(activity.number());
        } else {
            entity = mapped;
            number = calendarInfoSpringRepository.findNextNumber();
            entity.setNumber(number);
        }

        setType(entity);
        setStatus(entity, CalendarStatus.PUBLISHED);
        entity.setVisibility(calendarVisibilitySpringRepository.findByName(activity.visibility()
            .name())
            .orElseThrow(() -> new IllegalStateException("Missing calendar visibility " + activity.visibility())));

        created = calendarInfoSpringRepository.save(entity);
        saved = ActivityEntityMapper.toDomain(created);

        log.debug("Saved activity {}", saved);

        return saved;
    }

    private final void setStatus(final CalendarInfoEntity entity, final CalendarStatus status) {
        final CalendarStatusEntity statusEntity;

        statusEntity = calendarStatusSpringRepository.findByName(status)
            // TODO: use correct id
            .orElseThrow(() -> {
                log.error("Missing calendar status {}", status);
                return new MissingCalendarStatusException(ActivityEntityConstants.TYPE);
            });

        entity.setStatus(statusEntity);
    }

    private final void setType(final CalendarInfoEntity entity) {
        final CalendarTypeEntity type;

        type = calendarTypeSpringRepository.findByNumber(ActivityEntityConstants.TYPE)
            // TODO: use correct id
            .orElseThrow(() -> {
                log.error("Missing calendar type {}", ActivityEntityConstants.TYPE);
                return new MissingCalendarTypeException(ActivityEntityConstants.TYPE);
            });

        if (entity.getTypes() == null) {
            entity.setTypes(new HashSet<>());
        }

        entity.getTypes()
            .add(type);
    }

}
