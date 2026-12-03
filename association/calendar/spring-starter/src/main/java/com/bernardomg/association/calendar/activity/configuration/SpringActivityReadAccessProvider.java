
package com.bernardomg.association.calendar.activity.configuration;

import java.util.Objects;
import java.util.Optional;

import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.bernardomg.association.calendar.activity.usecase.service.ActivityReadAccessProvider;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.security.account.usecase.AccountProfileService;
import com.bernardomg.security.domain.permission.constant.Actions;
import com.bernardomg.security.springframework.access.interceptor.ResourcePermissionEvaluator;

public final class SpringActivityReadAccessProvider implements ActivityReadAccessProvider {

    private final AccountProfileService       accountProfileService;

    private final MemberRepository            memberRepository;

    private final ResourcePermissionEvaluator permissionEvaluator;

    private final AuthenticationTrustResolver trustResolver;

    public SpringActivityReadAccessProvider(final AccountProfileService accountProfileService,
            final MemberRepository memberRepository, final ResourcePermissionEvaluator permissionEvaluator,
            final AuthenticationTrustResolver trustResolver) {
        super();
        this.accountProfileService = Objects.requireNonNull(accountProfileService);
        this.memberRepository = Objects.requireNonNull(memberRepository);
        this.permissionEvaluator = Objects.requireNonNull(permissionEvaluator);
        this.trustResolver = Objects.requireNonNull(trustResolver);
    }

    @Override
    public final Optional<CalendarVisibility> getReadAccess() {
        final Authentication authentication;

        authentication = SecurityContextHolder.getContext()
            .getAuthentication();
        if ((authentication == null) || !authentication.isAuthenticated()
                || trustResolver.isAnonymous(authentication)) {
            return Optional.of(CalendarVisibility.PUBLIC);
        }
        if (permissionEvaluator.isAuthorized(authentication, "ACTIVITY", Actions.READ)) {
            return Optional.empty();
        }
        if (accountProfileService.getCurrentProfile()
            .map(profile -> memberRepository.isActive(profile.number()))
            .orElse(false)) {
            return Optional.of(CalendarVisibility.MEMBERS);
        }
        return Optional.of(CalendarVisibility.PUBLIC);
    }

}
