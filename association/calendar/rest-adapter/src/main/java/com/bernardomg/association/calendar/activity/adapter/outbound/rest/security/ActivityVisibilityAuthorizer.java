
package com.bernardomg.association.calendar.activity.adapter.outbound.rest.security;

import java.util.Objects;
import java.util.Optional;

import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.association.security.session.usecase.ActiveMemberInSessionProvider;
import com.bernardomg.security.domain.permission.constant.Actions;
import com.bernardomg.security.springframework.access.interceptor.ResourcePermissionEvaluator;

public final class ActivityVisibilityAuthorizer {

    private final ActiveMemberInSessionProvider activeMemberProvider;

    private final ResourcePermissionEvaluator   permissionEvaluator;

    private final AuthenticationTrustResolver   trustResolver;

    public ActivityVisibilityAuthorizer(final ActiveMemberInSessionProvider activeMemberProvider,
            final ResourcePermissionEvaluator permissionEvaluator, final AuthenticationTrustResolver trustResolver) {
        super();

        this.activeMemberProvider = Objects.requireNonNull(activeMemberProvider);
        this.permissionEvaluator = Objects.requireNonNull(permissionEvaluator);
        this.trustResolver = Objects.requireNonNull(trustResolver);
    }

    public final Optional<CalendarVisibility> getReadAccess() {
        final Authentication               authentication;
        final Optional<CalendarVisibility> visibility;

        authentication = SecurityContextHolder.getContext()
            .getAuthentication();
        if ((authentication == null) || !authentication.isAuthenticated()
                || trustResolver.isAnonymous(authentication)) {
            visibility = Optional.of(CalendarVisibility.PUBLIC);
        } else if (permissionEvaluator.isAuthorized(authentication, "ACTIVITY", Actions.READ)) {
            visibility = Optional.empty();
        } else if (activeMemberProvider.isActiveMember()) {
            visibility = Optional.of(CalendarVisibility.MEMBERS);
        } else {
            visibility = Optional.of(CalendarVisibility.PUBLIC);
        }

        return visibility;
    }

}
