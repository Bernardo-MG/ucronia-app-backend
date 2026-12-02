
package com.bernardomg.association.profile.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.profile.domain.repository.ProfileRepository;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.association.profile.test.configuration.factory.ProfileConstants;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("ProfileRepository - existsByIdentifier")
class ITProfileRepositoryExistsByIdentifier {

    @Autowired
    private ProfileRepository repository;

    @Test
    @DisplayName("When there is an existing identifier, then it exists")
    @ValidProfile
    void testExists_Existing() {
        final boolean exists;

        // WHEN
        exists = repository.existsByIdentifier(ProfileConstants.IDENTIFIER);

        // THEN
        Assertions.assertThat(exists)
            .as("When there is an existing identifier, then it exists")
            .isTrue();
    }

    @Test
    @DisplayName("When there is no profile, then nothing exists")
    void testExists_NoData() {
        final boolean exists;

        // WHEN
        exists = repository.existsByIdentifier(ProfileConstants.IDENTIFIER);

        // THEN
        Assertions.assertThat(exists)
            .as("When there is no profile, then nothing exists")
            .isFalse();
    }

    @Test
    @DisplayName("When there is a nonexistent identifier, then it doesn't exist")
    @ValidProfile
    void testExists_NotExisting() {
        final boolean exists;

        // WHEN
        exists = repository.existsByIdentifier("abc");

        // THEN
        Assertions.assertThat(exists)
            .as("When there is a nonexistent identifier, then it doesn't exist")
            .isFalse();
    }

}
