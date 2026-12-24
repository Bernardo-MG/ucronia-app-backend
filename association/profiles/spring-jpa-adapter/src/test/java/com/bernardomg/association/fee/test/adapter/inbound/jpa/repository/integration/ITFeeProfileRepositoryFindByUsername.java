
package com.bernardomg.association.fee.test.adapter.inbound.jpa.repository.integration;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.domain.model.FeeProfile;
import com.bernardomg.association.fee.domain.repository.FeeProfileRepository;
import com.bernardomg.association.fee.test.configuration.factory.FeeProfiles;
import com.bernardomg.association.fee.test.configuration.factory.UserConstants;
import com.bernardomg.association.profile.adapter.inbound.jpa.repository.ProfileSpringRepository;
import com.bernardomg.association.profile.domain.model.Name;
import com.bernardomg.association.profile.test.configuration.factory.ProfileConstants;
import com.bernardomg.association.security.user.test.configuration.data.annotation.ValidUser;
import com.bernardomg.association.security.user.test.configuration.data.annotation.ValidUserWithProfile;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaFeeProfileRepository - findByUsername")
class ITFeeProfileRepositoryFindByUsername {

    @Autowired
    private ProfileSpringRepository profileSpringRepository;

    @Autowired
    private FeeProfileRepository    repository;

    @Test
    @DisplayName("When the user exists, then it is returned")
    @ValidUserWithProfile
    void testFindByUsername() {
        final Optional<FeeProfile> profile;

        // WHEN
        profile = repository.findByUsername(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(profile)
            .as("When the user exists, then it is returned")
            .contains(FeeProfiles.valid());
    }

    @Test
    @DisplayName("When no data exists, then nothing is returned")
    void testFindByUsername_NoData() {
        final Optional<FeeProfile> profile;

        // WHEN
        profile = repository.findByUsername(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(profile)
            .as("When no data exists, then nothing is returned")
            .isEmpty();
    }

    @Test
    @DisplayName("When the profile doesn't exist, then nothing is returned")
    @ValidUser
    void testFindByUsername_NoMember() {
        final Optional<FeeProfile> profile;

        // WHEN
        profile = repository.findByUsername(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(profile)
            .as("When the profile doesn't exist, then nothing is returned")
            .isEmpty();
    }

    @Test
    @DisplayName("When an assigned profile name changes, then the updated name is returned")
    @ValidUserWithProfile
    void testFindByUsername_ProfileNameChange() {
        final Optional<FeeProfile> profile;

        // GIVEN
        repository.findByUsername(UserConstants.USERNAME);
        profileSpringRepository.findByNumber(ProfileConstants.NUMBER)
            .orElseThrow()
            .setFirstName(ProfileConstants.CHANGED_FIRST_NAME);

        // WHEN
        profile = repository.findByUsername(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(profile.map(FeeProfile::name)
            .map(Name::firstName))
            .as("The assigned profile has the updated first name")
            .contains(ProfileConstants.CHANGED_FIRST_NAME);
    }

}
