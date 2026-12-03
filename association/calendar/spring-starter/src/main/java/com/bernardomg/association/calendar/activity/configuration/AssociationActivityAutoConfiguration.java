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

package com.bernardomg.association.calendar.activity.configuration;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationTrustResolver;

import com.bernardomg.association.calendar.activity.adapter.inbound.jpa.repository.JpaActivityRepository;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.usecase.service.ActivityReadAccessProvider;
import com.bernardomg.association.calendar.activity.usecase.service.ActivityService;
import com.bernardomg.association.calendar.activity.usecase.service.DefaultActivityService;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarInfoSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarStatusSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarTypeSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarVisibilitySpringRepository;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.security.account.usecase.AccountProfileService;
import com.bernardomg.event.emitter.EventEmitter;
import com.bernardomg.security.springframework.access.interceptor.ResourcePermissionEvaluator;
import com.bernardomg.security.springframework.web.whitelist.WhitelistRoute;

@AutoConfiguration
@ComponentScan({ "com.bernardomg.association.calendar.activity.adapter.outbound.rest.controller" })
public class AssociationActivityAutoConfiguration {

    @Bean("activityReadAccessProvider")
    public ActivityReadAccessProvider getActivityReadAccessProvider(final AccountProfileService accountProfileService,
            final MemberRepository memberRepository, final ResourcePermissionEvaluator permissionEvaluator,
            final AuthenticationTrustResolver trustResolver) {
        return new SpringActivityReadAccessProvider(accountProfileService, memberRepository, permissionEvaluator,
            trustResolver);
    }

    @Bean("activityRepository")
    public ActivityRepository getActivityRepository(final CalendarInfoSpringRepository calendarInfoSpringRepository,
            final CalendarTypeSpringRepository calendarTypeSpringRepository,
            final CalendarStatusSpringRepository calendarStatusSpringRepository,
            final CalendarVisibilitySpringRepository calendarVisibilitySpringRepository) {
        return new JpaActivityRepository(calendarInfoSpringRepository, calendarTypeSpringRepository,
            calendarStatusSpringRepository, calendarVisibilitySpringRepository);
    }

    @Bean("activityService")
    public ActivityService getActivityService(final ActivityRepository activityRepository,
            final EventEmitter eventEmitter, final ActivityReadAccessProvider activityReadAccessProvider) {
        return new DefaultActivityService(activityRepository, eventEmitter, activityReadAccessProvider);
    }

    @Bean("activityWhitelist")
    public WhitelistRoute getOpenApiWhitelist() {
        return WhitelistRoute.of("/activity", HttpMethod.GET, HttpMethod.OPTIONS);
    }

}
