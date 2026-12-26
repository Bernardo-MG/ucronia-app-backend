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
import com.bernardomg.association.calendar.activity.adapter.inbound.jpa.repository.JpaPublicActivityRepository;
import com.bernardomg.association.calendar.activity.adapter.outbound.rest.security.ActivityVisibilityAuthorizer;
import com.bernardomg.association.calendar.activity.domain.repository.ActivityRepository;
import com.bernardomg.association.calendar.activity.domain.repository.PublicActivityRepository;
import com.bernardomg.association.calendar.activity.usecase.service.ActivityService;
import com.bernardomg.association.calendar.activity.usecase.service.DefaultActivityService;
import com.bernardomg.association.calendar.activity.usecase.service.DefaultPublicActivityService;
import com.bernardomg.association.calendar.activity.usecase.service.PublicActivityService;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarInfoSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarStatusSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarTypeSpringRepository;
import com.bernardomg.association.calendar.adapter.inbound.jpa.repository.CalendarVisibilitySpringRepository;
import com.bernardomg.association.security.session.usecase.ActiveMemberInSessionProvider;
import com.bernardomg.event.emitter.EventEmitter;
import com.bernardomg.security.springframework.web.whitelist.WhitelistRoute;

@AutoConfiguration
@ComponentScan({ "com.bernardomg.association.calendar.activity.adapter.outbound.rest.controller" })
public class AssociationActivityAutoConfiguration {

    @Bean("activityWhitelist")
    public WhitelistRoute getActivityDetailWhitelist() {
        return WhitelistRoute.of("/activity/public/{number}", HttpMethod.GET, HttpMethod.OPTIONS);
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
            final EventEmitter eventEmitter) {
        return new DefaultActivityService(activityRepository, eventEmitter);
    }

    @Bean("activityVisibilityAuthorizer")
    public ActivityVisibilityAuthorizer getActivityVisibilityAuthorizer(
            final ActiveMemberInSessionProvider activeMemberProvider, final AuthenticationTrustResolver trustResolver) {
        return new ActivityVisibilityAuthorizer(activeMemberProvider, trustResolver);
    }

    @Bean("activityWhitelist")
    public WhitelistRoute getActivityWhitelist() {
        return WhitelistRoute.of("/activity/public", HttpMethod.GET, HttpMethod.OPTIONS);
    }

    @Bean("publicActivityRepository")
    public PublicActivityRepository
            getPublicActivityRepository(final CalendarInfoSpringRepository calendarInfoSpringRepository) {
        return new JpaPublicActivityRepository(calendarInfoSpringRepository);
    }

    @Bean("publicActivityService")
    public PublicActivityService getPublicActivityService(final PublicActivityRepository publicActivityRepository) {
        return new DefaultPublicActivityService(publicActivityRepository);
    }

}
