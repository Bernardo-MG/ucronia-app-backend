
package com.bernardomg.association.calendar.activity.adapter.outbound.rest.security;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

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

@ExtendWith(MockitoExtension.class)
@DisplayName("ActivityVisibilityAuthorizer - getReadAccess")
class TestActivityVisibilityAuthorizer {

    @Mock
    private ActiveMemberInSessionProvider activeMemberProvider;

    @InjectMocks
    private ActivityVisibilityAuthorizer  authorizer;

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
        final CalendarVisibility visibility;

        // GIVEN
        authenticate();
        given(activeMemberProvider.isActiveMember()).willReturn(true);

        // WHEN
        visibility = authorizer.getReadAccess();

        // THEN
        Assertions.assertThat(visibility)
            .as("When the user is an active member, then member activities can be read")
            .isEqualTo(CalendarVisibility.MEMBERS);
    }

    @Test
    @DisplayName("When authentication is anonymous, then only public activities can be read")
    void testGetReadAccess_Anonymous() {
        final Authentication     authentication;
        final CalendarVisibility visibility;

        // GIVEN
        authentication = authenticate();
        given(trustResolver.isAnonymous(authentication)).willReturn(true);

        // WHEN
        visibility = authorizer.getReadAccess();

        // THEN
        Assertions.assertThat(visibility)
            .as("When authentication is anonymous, then only public activities can be read")
            .isEqualTo(CalendarVisibility.PUBLIC);
    }

    @Test
    @DisplayName("When the user is not an active member, then only public activities can be read")
    void testGetReadAccess_InactiveMember() {
        final CalendarVisibility visibility;

        // GIVEN
        authenticate();
        given(activeMemberProvider.isActiveMember()).willReturn(false);

        // WHEN
        visibility = authorizer.getReadAccess();

        // THEN
        Assertions.assertThat(visibility)
            .as("When the user is not an active member, then only public activities can be read")
            .isEqualTo(CalendarVisibility.PUBLIC);
    }

    @Test
    @DisplayName("When there is no authentication, then only public activities can be read")
    void testGetReadAccess_NoAuthentication() {
        final CalendarVisibility visibility;

        // GIVEN
        SecurityContextHolder.clearContext();

        // WHEN
        visibility = authorizer.getReadAccess();

        // THEN
        Assertions.assertThat(visibility)
            .as("When there is no authentication, then only public activities can be read")
            .isEqualTo(CalendarVisibility.PUBLIC);
    }

    @Test
    @DisplayName("When authentication is anonymous, then membership is not queried")
    void testGetReadAccess_Anonymous_NoMembershipQuery() {
        final Authentication authentication;

        // GIVEN
        authentication = authenticate();
        given(trustResolver.isAnonymous(authentication)).willReturn(true);

        // WHEN
        authorizer.getReadAccess();

        // THEN
        verifyNoInteractions(activeMemberProvider);
    }

    @Test
    @DisplayName("When there is no authentication, then membership is not queried")
    void testGetReadAccess_NoAuthentication_NoMembershipQuery() {
        // GIVEN
        SecurityContextHolder.clearContext();

        // WHEN
        authorizer.getReadAccess();

        // THEN
        verifyNoInteractions(activeMemberProvider, trustResolver);
    }

}
