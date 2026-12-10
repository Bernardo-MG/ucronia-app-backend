
package com.bernardomg.association.sponsor.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.profile.test.configuration.factory.ProfileConstants;
import com.bernardomg.association.sponsor.domain.repository.SponsorRepository;
import com.bernardomg.association.sponsor.test.configuration.data.annotation.SponsorWithEmail;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("SponsorRepository - existsByIdentifierForAnother")
class ITSponsorRepositoryExistsByIdentifierForAnother {

    @Autowired
    private SponsorRepository repository;

    @Test
    @DisplayName("When another sponsor is provided, then it exists")
    @SponsorWithEmail
    void testExists_AnotherUser() {
        final boolean exists;

        // WHEN
        exists = repository.existsByIdentifierForAnother(ProfileConstants.ALTERNATIVE_NUMBER,
            ProfileConstants.IDENTIFIER);

        // THEN
        Assertions.assertThat(exists)
            .as("When another sponsor is provided, then it exists")
            .isTrue();
    }

    @Test
    @DisplayName("When there is an existing identifier, then it exists")
    @SponsorWithEmail
    void testExists_Existing() {
        final boolean exists;

        // WHEN
        exists = repository.existsByIdentifierForAnother(ProfileConstants.NUMBER, ProfileConstants.IDENTIFIER);

        // THEN
        Assertions.assertThat(exists)
            .as("When there is an existing identifier, then it exists")
            .isFalse();
    }

    @Test
    @DisplayName("When there is no sponsor, then nothing exists")
    void testExists_NoData() {
        final boolean exists;

        // WHEN
        exists = repository.existsByIdentifierForAnother(ProfileConstants.NUMBER, ProfileConstants.IDENTIFIER);

        // THEN
        Assertions.assertThat(exists)
            .as("When there is no sponsor, then nothing exists")
            .isFalse();
    }

    @Test
    @DisplayName("When there is a nonexistent identifier, then it doesn't exist")
    @SponsorWithEmail
    void testExists_NotExisting() {
        final boolean exists;

        // WHEN
        exists = repository.existsByIdentifierForAnother(ProfileConstants.NUMBER, "abc");

        // THEN
        Assertions.assertThat(exists)
            .as("When there is a nonexistent identifier, then it doesn't exist")
            .isFalse();
    }

}
