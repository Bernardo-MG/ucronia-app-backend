
package com.bernardomg.association.security.session.test.usecase.unit;

import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.security.account.usecase.AccountProfileService;
import com.bernardomg.association.security.session.usecase.DefaultActiveMemberInSessionProvider;
import com.bernardomg.association.security.user.domain.model.UserProfile;
import com.bernardomg.association.security.user.test.configuration.factory.UserProfiles;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultActiveMemberInSessionProvider - isActiveMember")
class TestActiveMemberInSessionProvider {

    @Mock
    private AccountProfileService                accountProfileService;

    @Mock
    private MemberRepository                     memberRepository;

    @InjectMocks
    private DefaultActiveMemberInSessionProvider provider;

    @Test
    @DisplayName("When the current profile belongs to an active member, then it returns true")
    void testIsActiveMember_Active() {
        final UserProfile profile;
        final boolean     active;

        // GIVEN
        profile = UserProfiles.valid();
        given(accountProfileService.getCurrentProfile()).willReturn(Optional.of(profile));
        given(memberRepository.isActive(profile.number())).willReturn(true);

        // WHEN
        active = provider.isActiveMember();

        // THEN
        Assertions.assertThat(active)
            .isTrue();
    }

    @Test
    @DisplayName("When the current profile does not belong to an active member, then it returns false")
    void testIsActiveMember_Inactive() {
        final UserProfile profile;
        final boolean     active;

        // GIVEN
        profile = UserProfiles.valid();
        given(accountProfileService.getCurrentProfile()).willReturn(Optional.of(profile));
        given(memberRepository.isActive(profile.number())).willReturn(false);

        // WHEN
        active = provider.isActiveMember();

        // THEN
        Assertions.assertThat(active)
            .isFalse();
    }

    @Test
    @DisplayName("When there is no current profile, then it returns false")
    void testIsActiveMember_NoProfile() {
        final boolean active;

        // GIVEN
        given(accountProfileService.getCurrentProfile()).willReturn(Optional.empty());

        // WHEN
        active = provider.isActiveMember();

        // THEN
        Assertions.assertThat(active)
            .isFalse();
    }

}
