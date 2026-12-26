
package com.bernardomg.association.calendar.activity.adapter.outbound.rest.security;

import java.util.Objects;

import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.association.security.session.usecase.ActiveMemberInSessionProvider;

public final class ActivityVisibilityAuthorizer {

    private final ActiveMemberInSessionProvider activeMemberProvider;

    private final AuthenticationTrustResolver   trustResolver;

    public ActivityVisibilityAuthorizer(final ActiveMemberInSessionProvider activeMemberProvider,
            final AuthenticationTrustResolver trustResolver) {
        super();

        this.activeMemberProvider = Objects.requireNonNull(activeMemberProvider);
        this.trustResolver = Objects.requireNonNull(trustResolver);
    }

    public final CalendarVisibility getReadAccess() {
        final Authentication     authentication;
        final CalendarVisibility visibility;

        authentication = SecurityContextHolder.getContext()
            .getAuthentication();
        if (((authentication == null) || !authentication.isAuthenticated()
                || trustResolver.isAnonymous(authentication)) || !activeMemberProvider.isActiveMember()) {
            visibility = CalendarVisibility.PUBLIC;
        } else {
            visibility = CalendarVisibility.MEMBERS;
        }

        return visibility;
    }

}
