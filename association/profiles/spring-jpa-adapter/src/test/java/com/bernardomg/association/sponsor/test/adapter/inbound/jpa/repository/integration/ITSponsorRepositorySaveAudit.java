
package com.bernardomg.association.sponsor.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.profile.adapter.inbound.jpa.repository.ProfileSpringRepository;
import com.bernardomg.association.sponsor.domain.model.Sponsor;
import com.bernardomg.association.sponsor.domain.repository.SponsorRepository;
import com.bernardomg.association.sponsor.test.configuration.data.annotation.ValidSponsor;
import com.bernardomg.association.sponsor.test.configuration.factory.Sponsors;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaSponsorRepository - save")
class ITSponsorRepositorySaveAudit {

    @Autowired
    private ProfileSpringRepository profileSpringRepository;

    @Autowired
    private SponsorRepository       repository;

    @Test
    @DisplayName("When a sponsor is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final Sponsor sponsor;
        final Sponsor saved;

        // GIVEN
        sponsor = Sponsors.valid();

        // WHEN
        saved = repository.save(sponsor);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a sponsor is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final Sponsor sponsor;

        // GIVEN
        sponsor = Sponsors.valid();

        // WHEN
        repository.save(sponsor);

        // THEN
        Assertions.assertThat(profileSpringRepository.findAll())
            .as("The new sponsor has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the sponsor first name changes, then the original creation timestamp is preserved")
    @ValidSponsor
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Sponsor sponsor;
        final Instant createdAt;

        // GIVEN
        sponsor = Sponsors.firstNameChange();
        createdAt = Objects.requireNonNull(profileSpringRepository.findByNumber(sponsor.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(sponsor);

        // THEN
        Assertions.assertThat(profileSpringRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the sponsor first name changes, then the original creation timestamp is returned")
    @ValidSponsor
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Sponsor sponsor;
        final Sponsor saved;
        final Instant createdAt;

        // GIVEN
        sponsor = Sponsors.firstNameChange();
        createdAt = Objects.requireNonNull(profileSpringRepository.findByNumber(sponsor.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(sponsor);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the sponsor first name changes, then the update timestamp is recorded")
    @ValidSponsor
    void testSave_Existing_UpdateAudit() {
        final Sponsor sponsor;

        // GIVEN
        sponsor = Sponsors.firstNameChange();

        // WHEN
        repository.save(sponsor);

        // THEN
        Assertions.assertThat(profileSpringRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
