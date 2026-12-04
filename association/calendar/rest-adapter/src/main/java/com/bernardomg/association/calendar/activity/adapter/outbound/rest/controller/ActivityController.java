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

package com.bernardomg.association.calendar.activity.adapter.outbound.rest.controller;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.RestController;

import com.bernardomg.association.calendar.activity.adapter.outbound.rest.dto.ActivityCreationDto;
import com.bernardomg.association.calendar.activity.adapter.outbound.rest.dto.ActivityPageResponseDto;
import com.bernardomg.association.calendar.activity.adapter.outbound.rest.dto.ActivityResponseDto;
import com.bernardomg.association.calendar.activity.adapter.outbound.rest.dto.ActivityUpdateDto;
import com.bernardomg.association.calendar.activity.adapter.outbound.rest.model.ActivityDtoMapper;
import com.bernardomg.association.calendar.activity.adapter.outbound.rest.security.ActivityVisibilityAuthorizer;
import com.bernardomg.association.calendar.activity.domain.filter.ActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.usecase.service.ActivityService;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.framework.security.access.annotation.RequireResourceAuthorization;
import com.bernardomg.framework.security.access.annotation.Unsecured;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.pagination.web.WebSorting;
import com.bernardomg.security.domain.permission.constant.Actions;

/**
 * Activity REST controller.
 *
 * @author Bernardo Mart&iacute;nez Garrido
 *
 */
@RestController
public class ActivityController implements ActivityApi {

    /**
     * Activity service.
     */
    private final ActivityService              service;

    private final ActivityVisibilityAuthorizer visibilityAuthorizer;

    public ActivityController(final ActivityService service, final ActivityVisibilityAuthorizer visibilityAuthorizer) {
        super();

        this.service = service;
        this.visibilityAuthorizer = visibilityAuthorizer;
    }

    @Override
    @RequireResourceAuthorization(resource = "ACTIVITY", action = Actions.CREATE)
    public ActivityResponseDto createActivity(final ActivityCreationDto activityCreationDto) {
        final Activity activity;
        final Activity toCreate;

        toCreate = ActivityDtoMapper.toDomain(activityCreationDto);
        activity = service.create(toCreate);

        return ActivityDtoMapper.toResponseDto(activity);
    }

    @Override
    @RequireResourceAuthorization(resource = "ACTIVITY", action = Actions.DELETE)
    public ActivityResponseDto deleteActivity(final Long number) {
        final Activity activity;

        activity = service.delete(number);

        return ActivityDtoMapper.toResponseDto(activity);
    }

    @Override
    @Unsecured
    public ActivityPageResponseDto getAllActivities(final Integer page, final Integer size, final List<String> sort,
            final Instant from, final Instant to) {
        final ActivityFilter               filter;
        final Pagination                   pagination;
        final Sorting                      sorting;
        final Page<Activity>               activities;
        final Optional<CalendarVisibility> visibility;

        pagination = new Pagination(page, size);
        sorting = WebSorting.toSorting(sort);
        visibility = visibilityAuthorizer.getReadAccess();
        filter = new ActivityFilter(Optional.ofNullable(from), Optional.ofNullable(to), visibility);
        activities = service.getAll(filter, pagination, sorting);

        return ActivityDtoMapper.toResponseDto(activities);
    }

    @Override
    @Unsecured
    public ActivityResponseDto getOneActivity(final Long number) {
        final Optional<Activity>           activity;
        final Optional<CalendarVisibility> visibility;

        visibility = visibilityAuthorizer.getReadAccess();
        activity = service.getOne(number, visibility);

        return ActivityDtoMapper.toResponseDto(activity);
    }

    @Override
    @RequireResourceAuthorization(resource = "ACTIVITY", action = Actions.UPDATE)
    public ActivityResponseDto updateActivity(final Long number, final ActivityUpdateDto activityUpdateDto) {
        final Activity activity;
        final Activity updated;

        activity = ActivityDtoMapper.toDomain(number, activityUpdateDto);
        updated = service.update(activity);
        return ActivityDtoMapper.toResponseDto(updated);
    }

}
