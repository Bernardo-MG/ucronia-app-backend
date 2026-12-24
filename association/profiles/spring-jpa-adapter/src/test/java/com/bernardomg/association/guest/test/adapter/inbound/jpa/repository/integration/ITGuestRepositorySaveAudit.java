
package com.bernardomg.association.guest.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.guest.domain.model.Guest;
import com.bernardomg.association.guest.domain.repository.GuestRepository;
import com.bernardomg.association.guest.test.configuration.data.annotation.ValidGuest;
import com.bernardomg.association.guest.test.configuration.factory.Guests;
import com.bernardomg.association.profile.adapter.inbound.jpa.repository.ProfileSpringRepository;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaGuestRepository - save")
class ITGuestRepositorySaveAudit {

    @Autowired
    private ProfileSpringRepository profileSpringRepository;

    @Autowired
    private GuestRepository         repository;

    @Test
    @DisplayName("When a guest is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final Guest guest;
        final Guest saved;

        // GIVEN
        guest = Guests.noGames();

        // WHEN
        saved = repository.save(guest);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a guest is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final Guest guest;

        // GIVEN
        guest = Guests.noGames();

        // WHEN
        repository.save(guest);

        // THEN
        Assertions.assertThat(profileSpringRepository.findAll())
            .as("The new guest has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the guest first name changes, then the original creation timestamp is preserved")
    @ValidGuest
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Guest   guest;
        final Instant createdAt;

        // GIVEN
        guest = Guests.firstNameChange();
        createdAt = Objects.requireNonNull(profileSpringRepository.findByNumber(guest.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(guest);

        // THEN
        Assertions.assertThat(profileSpringRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the guest first name changes, then the original creation timestamp is returned")
    @ValidGuest
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Guest   guest;
        final Guest   saved;
        final Instant createdAt;

        // GIVEN
        guest = Guests.firstNameChange();
        createdAt = Objects.requireNonNull(profileSpringRepository.findByNumber(guest.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(guest);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the guest first name changes, then the update timestamp is recorded")
    @ValidGuest
    void testSave_Existing_UpdateAudit() {
        final Guest guest;

        // GIVEN
        guest = Guests.firstNameChange();

        // WHEN
        repository.save(guest);

        // THEN
        Assertions.assertThat(profileSpringRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
