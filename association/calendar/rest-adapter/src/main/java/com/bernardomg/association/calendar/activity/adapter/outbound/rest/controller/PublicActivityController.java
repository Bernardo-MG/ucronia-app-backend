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

import com.bernardomg.association.calendar.activity.adapter.outbound.rest.dto.PublicActivityPageResponseDto;
import com.bernardomg.association.calendar.activity.adapter.outbound.rest.dto.PublicActivityResponseDto;
import com.bernardomg.association.calendar.activity.adapter.outbound.rest.model.PublicActivityDtoMapper;
import com.bernardomg.association.calendar.activity.adapter.outbound.rest.security.ActivityVisibilityAuthorizer;
import com.bernardomg.association.calendar.activity.domain.filter.PublicActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.activity.usecase.service.PublicActivityService;
import com.bernardomg.framework.security.access.annotation.Unsecured;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.pagination.web.WebSorting;

@RestController
public class PublicActivityController implements PublicActivityApi {

    private final PublicActivityService        service;

    private final ActivityVisibilityAuthorizer visibilityAuthorizer;

    public PublicActivityController(final PublicActivityService service,
            final ActivityVisibilityAuthorizer visibilityAuthorizer) {
        super();

        this.service = service;
        this.visibilityAuthorizer = visibilityAuthorizer;
    }

    @Override
    @Unsecured
    public PublicActivityPageResponseDto getAllPublicActivities(final Integer page, final Integer size,
            final List<String> sort, final Instant from, final Instant to) {
        final PublicActivityFilter filter;
        final Pagination           pagination;
        final Sorting              sorting;
        final Page<PublicActivity> activities;

        pagination = new Pagination(page, size);
        sorting = WebSorting.toSorting(sort);
        filter = new PublicActivityFilter(Optional.ofNullable(from), Optional.ofNullable(to),
            visibilityAuthorizer.getReadAccess());

        activities = service.getAll(filter, pagination, sorting);

        return PublicActivityDtoMapper.toResponseDto(activities);
    }

    @Override
    @Unsecured
    public PublicActivityResponseDto getOnePublicActivity(final Long number) {
        final Optional<PublicActivity> activity;

        activity = service.getOne(number, visibilityAuthorizer.getReadAccess());

        return PublicActivityDtoMapper.toResponseDto(activity);
    }

}
