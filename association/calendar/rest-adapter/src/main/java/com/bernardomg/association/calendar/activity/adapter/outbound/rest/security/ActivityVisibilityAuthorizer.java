
package com.bernardomg.association.calendar.activity.adapter.outbound.rest.security;

import java.util.Objects;
import java.util.Optional;

import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.security.account.usecase.AccountProfileService;
import com.bernardomg.security.domain.permission.constant.Actions;
import com.bernardomg.security.springframework.access.interceptor.ResourcePermissionEvaluator;

/**
 * TODO: move to a security module
 */
public final class ActivityVisibilityAuthorizer {

    private final AccountProfileService       accountProfileService;

    private final MemberRepository            memberRepository;

    private final ResourcePermissionEvaluator permissionEvaluator;

    private final AuthenticationTrustResolver trustResolver;

    public ActivityVisibilityAuthorizer(final AccountProfileService accountProfileService,
            final MemberRepository memberRepository, final ResourcePermissionEvaluator permissionEvaluator,
            final AuthenticationTrustResolver trustResolver) {
        super();

        this.accountProfileService = Objects.requireNonNull(accountProfileService);
        this.memberRepository = Objects.requireNonNull(memberRepository);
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
        } else if (accountProfileService.getCurrentProfile()
            .map(profile -> memberRepository.isActive(profile.number()))
            .orElse(false)) {
            visibility = Optional.of(CalendarVisibility.MEMBERS);
        } else {
            visibility = Optional.of(CalendarVisibility.PUBLIC);
        }

        return visibility;
    }

}
