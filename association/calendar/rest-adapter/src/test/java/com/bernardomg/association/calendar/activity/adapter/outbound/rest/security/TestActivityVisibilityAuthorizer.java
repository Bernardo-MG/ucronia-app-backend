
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
import com.bernardomg.association.security.session.usecase.ActiveMemberInSessionProvider;
import com.bernardomg.security.domain.permission.constant.Actions;
import com.bernardomg.security.springframework.access.interceptor.ResourcePermissionEvaluator;

@ExtendWith(MockitoExtension.class)
@DisplayName("ActivityVisibilityAuthorizer - getReadAccess")
class TestActivityVisibilityAuthorizer {

    @Mock
    private ActiveMemberInSessionProvider activeMemberProvider;

    @InjectMocks
    private ActivityVisibilityAuthorizer  authorizer;

    @Mock
    private ResourcePermissionEvaluator   permissionEvaluator;

    @Mock
    private AuthenticationTrustResolver   trustResolver;

    private Authentication authenticate() {
        final Authentication authentication;

        authentication = new TestingAuthenticationToken("user", "password", "ROLE_USER");
        SecurityContextHolder.getContext()
            .setAuthentication(authentication);
        return authentication;
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("When the user is an active member, then member activities can be read")
    void testGetReadAccess_ActiveMember() {
        final Optional<CalendarVisibility> visibility;

        // GIVEN
        authenticate();
        given(activeMemberProvider.isActiveMember()).willReturn(true);

        // WHEN
        visibility = authorizer.getReadAccess();

        // THEN
        Assertions.assertThat(visibility)
            .as("When the user is an active member, then member activities can be read")
            .contains(CalendarVisibility.MEMBERS);
    }

    @Test
    @DisplayName("When authentication is anonymous, then only public activities can be read")
    void testGetReadAccess_Anonymous() {
        final Authentication               authentication;
        final Optional<CalendarVisibility> visibility;

        // GIVEN
        authentication = authenticate();
        given(trustResolver.isAnonymous(authentication)).willReturn(true);

        // WHEN
        visibility = authorizer.getReadAccess();

        // THEN
        Assertions.assertThat(visibility)
            .as("When authentication is anonymous, then only public activities can be read")
            .contains(CalendarVisibility.PUBLIC);
        verifyNoInteractions(activeMemberProvider, permissionEvaluator);
    }

    @Test
    @DisplayName("When activity read permission is granted, then all activities can be read")
    void testGetReadAccess_Authorized() {
        final Authentication               authentication;
        final Optional<CalendarVisibility> visibility;

        // GIVEN
        authentication = authenticate();
        given(permissionEvaluator.isAuthorized(authentication, "ACTIVITY", Actions.READ)).willReturn(true);

        // WHEN
        visibility = authorizer.getReadAccess();

        // THEN
        Assertions.assertThat(visibility)
            .as("When activity read permission is granted, then all activities can be read")
            .isEmpty();
        verifyNoInteractions(activeMemberProvider);
    }

    @Test
    @DisplayName("When the user is not an active member, then only public activities can be read")
    void testGetReadAccess_InactiveMember() {
        final Optional<CalendarVisibility> visibility;

        // GIVEN
        authenticate();
        given(activeMemberProvider.isActiveMember()).willReturn(false);

        // WHEN
        visibility = authorizer.getReadAccess();

        // THEN
        Assertions.assertThat(visibility)
            .as("When the user is not an active member, then only public activities can be read")
            .contains(CalendarVisibility.PUBLIC);
    }

    @Test
    @DisplayName("When there is no authentication, then only public activities can be read")
    void testGetReadAccess_NoAuthentication() {
        final Optional<CalendarVisibility> visibility;

        // GIVEN
        SecurityContextHolder.clearContext();

        // WHEN
        visibility = authorizer.getReadAccess();

        // THEN
        Assertions.assertThat(visibility)
            .as("When there is no authentication, then only public activities can be read")
            .contains(CalendarVisibility.PUBLIC);
        verifyNoInteractions(activeMemberProvider, permissionEvaluator, trustResolver);
    }

}
