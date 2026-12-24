
package com.bernardomg.association.security.user.test.adapter.inbound.jpa.repository.integration;

import java.util.Collection;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.security.user.adapter.inbound.jpa.model.UserAssignedProfileEntity;
import com.bernardomg.association.security.user.adapter.inbound.jpa.repository.UserAssignedProfileSpringRepository;
import com.bernardomg.association.security.user.domain.exception.MissingUserProfileException;
import com.bernardomg.association.security.user.domain.model.UserProfile;
import com.bernardomg.association.security.user.domain.repository.UserProfileRepository;
import com.bernardomg.association.security.user.test.TestApplication;
import com.bernardomg.association.security.user.test.configuration.data.annotation.AlternativeProfile;
import com.bernardomg.association.security.user.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.association.security.user.test.configuration.data.annotation.ValidUser;
import com.bernardomg.association.security.user.test.configuration.data.annotation.ValidUserWithProfile;
import com.bernardomg.association.security.user.test.configuration.factory.UserConstants;
import com.bernardomg.association.security.user.test.configuration.factory.UserProfileConstants;
import com.bernardomg.association.security.user.test.configuration.factory.UserProfiles;
import com.bernardomg.security.domain.user.exception.MissingUsernameException;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaUserProfileRepository - assignProfile")
class ITUserProfileRepositorySave {

    @Autowired
    private UserProfileRepository               repository;

    @Autowired
    private UserAssignedProfileSpringRepository userProfileSpringRepository;

    @Test
    @DisplayName("When the data already exists, then the relationship is persisted")
    @ValidUserWithProfile
    @AlternativeProfile
    void testAssignProfile_Existing_PersistedData() {
        final Collection<UserAssignedProfileEntity> profiles;

        // WHEN
        repository.assignProfile(UserConstants.USERNAME, UserProfileConstants.ALTERNATIVE_NUMBER);

        // THEN
        profiles = userProfileSpringRepository.findAll();
        SoftAssertions.assertSoftly(softly -> {
            final UserAssignedProfileEntity profile;

            softly.assertThat(profiles)
                .as("When the data already exists, then the relationship is persisted")
                .hasSize(1);

            profile = profiles.iterator()
                .next();
            softly.assertThat(profile.getUserId())
                .as("When the data already exists, then the relationship is persisted")
                .isNotNull();
            softly.assertThat(profile.getProfile()
                .getNumber())
                .as("When the data already exists, then the relationship is persisted")
                .isEqualTo(UserProfileConstants.ALTERNATIVE_NUMBER);
            softly.assertThat(profile.getUser()
                .getUsername())
                .as("When the data already exists, then the relationship is persisted")
                .isEqualTo(UserConstants.USERNAME);
        });
    }

    @Test
    @DisplayName("When there is valid data, then the created relationship is returned")
    @ValidUserWithProfile
    @AlternativeProfile
    void testAssignProfile_Existing_ReturnedData() {
        final UserProfile profile;

        // WHEN
        profile = repository.assignProfile(UserConstants.USERNAME, UserProfileConstants.ALTERNATIVE_NUMBER);

        // THEN
        Assertions.assertThat(profile)
            .as("When there is valid data, then the created relationship is returned")
            .isEqualTo(UserProfiles.alternativeProfile());
    }

    @Test
    @DisplayName("When the profile is missing, then assignment fails")
    @ValidUser
    void testAssignProfile_MissingProfile() {
        final ThrowingCallable action;

        // WHEN
        action = () -> repository.assignProfile(UserConstants.USERNAME, UserProfileConstants.NUMBER);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing profile is reported")
            .isInstanceOf(MissingUserProfileException.class);
    }

    @Test
    @DisplayName("When the user is missing, then assignment fails")
    @ValidProfile
    void testAssignProfile_MissingUser() {
        final ThrowingCallable action;

        // WHEN
        action = () -> repository.assignProfile(UserConstants.USERNAME, UserProfileConstants.NUMBER);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing user is reported")
            .isInstanceOf(MissingUsernameException.class);
    }

    @Test
    @DisplayName("When there is valid data, then the relationship is persisted")
    @ValidUser
    @ValidProfile
    void testAssignProfile_PersistedData() {
        final Collection<UserAssignedProfileEntity> profiles;

        // WHEN
        repository.assignProfile(UserConstants.USERNAME, UserProfileConstants.NUMBER);

        // THEN
        profiles = userProfileSpringRepository.findAll();
        SoftAssertions.assertSoftly(softly -> {
            final UserAssignedProfileEntity profile;

            softly.assertThat(profiles)
                .as("When there is valid data, then the relationship is persisted")
                .hasSize(1);

            profile = profiles.iterator()
                .next();
            softly.assertThat(profile.getUserId())
                .as("When there is valid data, then the relationship is persisted")
                .isNotNull();
            softly.assertThat(profile.getProfile()
                .getNumber())
                .as("When there is valid data, then the relationship is persisted")
                .isEqualTo(UserProfileConstants.NUMBER);
            softly.assertThat(profile.getUser()
                .getUsername())
                .as("When there is valid data, then the relationship is persisted")
                .isEqualTo(UserConstants.USERNAME);
        });
    }

    @Test
    @DisplayName("When there is valid data, then the created relationship is returned")
    @ValidUser
    @ValidProfile
    void testAssignProfile_ReturnedData() {
        final UserProfile profile;

        // WHEN
        profile = repository.assignProfile(UserConstants.USERNAME, UserProfileConstants.NUMBER);

        // THEN
        Assertions.assertThat(profile)
            .as("When there is valid data, then the created relationship is returned")
            .isEqualTo(UserProfiles.valid());
    }

}
