
package com.bernardomg.association.library.lending.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.book.test.configuration.data.annotation.FullFictionBook;
import com.bernardomg.association.library.lending.adapter.inbound.jpa.repository.BookLendingSpringRepository;
import com.bernardomg.association.library.lending.domain.model.BookLending;
import com.bernardomg.association.library.lending.domain.repository.BookLendingRepository;
import com.bernardomg.association.library.lending.test.configuration.data.annotation.LentBookLending;
import com.bernardomg.association.library.lending.test.configuration.factory.BookLendings;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaBookLendingRepository - save")
class ITBookLendingRepositorySaveAudit {

    @Autowired
    private BookLendingRepository       repository;

    @Autowired
    private BookLendingSpringRepository springRepository;

    @Test
    @DisplayName("When a book lending is created, then the creation timestamp is returned")
    @ValidProfile
    @FullFictionBook
    void testSave_Created_CreationAudit() {
        final BookLending lending;
        final BookLending saved;

        // GIVEN
        lending = BookLendings.lent();

        // WHEN
        saved = repository.save(lending);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a book lending is created, then the update timestamp is not set")
    @ValidProfile
    @FullFictionBook
    void testSave_Created_NoUpdateAudit() {
        final BookLending lending;

        // GIVEN
        lending = BookLendings.lent();

        // WHEN
        repository.save(lending);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new book lending has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the lent book is returned, then the original creation timestamp is preserved")
    @ValidProfile
    @FullFictionBook
    @LentBookLending
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final BookLending lending;
        final Instant     createdAt;

        // GIVEN
        lending = BookLendings.returned();
        createdAt = Objects.requireNonNull(springRepository.findAll()
            .iterator()
            .next()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(lending);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the lent book is returned, then the original creation timestamp is returned")
    @ValidProfile
    @FullFictionBook
    @LentBookLending
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final BookLending lending;
        final BookLending saved;
        final Instant     createdAt;

        // GIVEN
        lending = BookLendings.returned();
        createdAt = Objects.requireNonNull(springRepository.findAll()
            .iterator()
            .next()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(lending);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the lent book is returned, then the update timestamp is recorded")
    @ValidProfile
    @FullFictionBook
    @LentBookLending
    void testSave_Existing_UpdateAudit() {
        final BookLending lending;

        // GIVEN
        lending = BookLendings.returned();

        // WHEN
        repository.save(lending);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
