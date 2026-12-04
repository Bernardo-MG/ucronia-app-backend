
package com.bernardomg.association.calendar.activity.adapter.outbound.rest.security;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.profile.domain.model.Name;
import com.bernardomg.association.security.account.usecase.AccountProfileService;
import com.bernardomg.association.security.user.domain.model.UserProfile;
import com.bernardomg.security.domain.permission.constant.Actions;
import com.bernardomg.security.springframework.access.interceptor.ResourcePermissionEvaluator;

@ExtendWith(MockitoExtension.class)
@DisplayName("ActivityVisibilityAuthorizer - getReadAccess")
class TestActivityVisibilityAuthorizer {

    @Mock
    private AccountProfileService        accountProfileService;

    @InjectMocks
    private ActivityVisibilityAuthorizer authorizer;

    @Mock
    private MemberRepository             memberRepository;

    @Mock
    private ResourcePermissionEvaluator  permissionEvaluator;

    @Mock
    private AuthenticationTrustResolver  trustResolver;

    private Authentication authenticate() {
        final Authentication authentication = new TestingAuthenticationToken("user", "password", "ROLE_USER");
        SecurityContextHolder.getContext()
            .setAuthentication(authentication);
        return authentication;
    }

    private UserProfile profile() {
        return new UserProfile(Optional.empty(), 1L, new Name("First", "Last", Optional.empty()));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("When the user is an active member, then member activities can be read")
    void testGetReadAccess_ActiveMember() {
        authenticate();
        given(accountProfileService.getCurrentProfile()).willReturn(Optional.of(profile()));
        given(memberRepository.isActive(1L)).willReturn(true);

        Assertions.assertThat(authorizer.getReadAccess())
            .contains(CalendarVisibility.MEMBERS);
    }

    @Test
    @DisplayName("When authentication is anonymous, then only public activities can be read")
    void testGetReadAccess_Anonymous() {
        final Authentication authentication = authenticate();
        given(trustResolver.isAnonymous(authentication)).willReturn(true);

        Assertions.assertThat(authorizer.getReadAccess())
            .contains(CalendarVisibility.PUBLIC);
        verifyNoInteractions(accountProfileService, memberRepository, permissionEvaluator);
    }

    @Test
    @DisplayName("When activity read permission is granted, then all activities can be read")
    void testGetReadAccess_Authorized() {
        final Authentication authentication = authenticate();
        given(permissionEvaluator.isAuthorized(authentication, "ACTIVITY", Actions.READ)).willReturn(true);

        Assertions.assertThat(authorizer.getReadAccess())
            .isEmpty();
        verifyNoInteractions(accountProfileService, memberRepository);
    }

    @Test
    @DisplayName("When the user is not an active member, then only public activities can be read")
    void testGetReadAccess_InactiveMember() {
        authenticate();
        given(accountProfileService.getCurrentProfile()).willReturn(Optional.of(profile()));
        given(memberRepository.isActive(1L)).willReturn(false);

        Assertions.assertThat(authorizer.getReadAccess())
            .contains(CalendarVisibility.PUBLIC);
    }

    @Test
    @DisplayName("When there is no authentication, then only public activities can be read")
    void testGetReadAccess_NoAuthentication() {
        SecurityContextHolder.clearContext();

        Assertions.assertThat(authorizer.getReadAccess())
            .contains(CalendarVisibility.PUBLIC);
        verifyNoInteractions(accountProfileService, memberRepository, permissionEvaluator, trustResolver);
    }

    @Test
    @DisplayName("When the user has no profile, then only public activities can be read")
    void testGetReadAccess_NoProfile() {
        authenticate();
        given(accountProfileService.getCurrentProfile()).willReturn(Optional.empty());

        Assertions.assertThat(authorizer.getReadAccess())
            .contains(CalendarVisibility.PUBLIC);
        verifyNoInteractions(memberRepository);
    }

}
