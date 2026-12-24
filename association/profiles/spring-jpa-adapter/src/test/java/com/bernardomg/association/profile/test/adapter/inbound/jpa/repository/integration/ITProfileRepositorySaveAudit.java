
package com.bernardomg.association.profile.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ProfileEntity;
import com.bernardomg.association.profile.adapter.inbound.jpa.repository.ProfileSpringRepository;
import com.bernardomg.association.profile.domain.model.Profile;
import com.bernardomg.association.profile.domain.repository.ProfileRepository;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.association.profile.test.configuration.factory.Profiles;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaProfileRepository - save")
class ITProfileRepositorySaveAudit {

    @Autowired
    private ProfileRepository       repository;

    @Autowired
    private ProfileSpringRepository springRepository;

    @Test
    @DisplayName("When a profile is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final Profile profile;
        final Profile saved;

        // GIVEN
        profile = Profiles.valid();

        // WHEN
        saved = repository.save(profile);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a profile is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final Profile profile;

        // GIVEN
        profile = Profiles.valid();

        // WHEN
        repository.save(profile);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new profile has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the profile first name changes, then the original creation timestamp is preserved in the database")
    @ValidProfile
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Profile                 profile;
        final ProfileEntity           existing;
        final Instant                 createdAt;
        final Iterable<ProfileEntity> entities;

        // GIVEN
        profile = Profiles.firstNameChange();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(profile);

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When the profile first name changes, then the original creation timestamp is preserved in the database")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the profile first name changes, then the original creation timestamp is returned")
    @ValidProfile
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Profile       profile;
        final ProfileEntity existing;
        final Instant       createdAt;
        final Profile       saved;

        // GIVEN
        profile = Profiles.firstNameChange();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(profile);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("When the profile first name changes, then the original creation timestamp is returned")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the profile first name changes, then the update timestamp is recorded")
    @ValidProfile
    void testSave_Existing_UpdateAudit() {
        final Profile profile;

        // GIVEN
        profile = Profiles.firstNameChange();

        // WHEN
        repository.save(profile);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
