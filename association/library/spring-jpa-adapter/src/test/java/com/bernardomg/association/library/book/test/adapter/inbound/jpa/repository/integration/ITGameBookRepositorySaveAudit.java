
package com.bernardomg.association.library.book.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.book.adapter.inbound.jpa.repository.GameBookSpringRepository;
import com.bernardomg.association.library.book.domain.model.GameBook;
import com.bernardomg.association.library.book.domain.repository.GameBookRepository;
import com.bernardomg.association.library.book.test.configuration.data.annotation.MinimalGameBook;
import com.bernardomg.association.library.book.test.configuration.factory.GameBooks;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaGameBookRepository - save")
class ITGameBookRepositorySaveAudit {

    @Autowired
    private GameBookRepository       repository;

    @Autowired
    private GameBookSpringRepository springRepository;

    @Test
    @DisplayName("When a game book is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final GameBook book;
        final GameBook saved;

        // GIVEN
        book = GameBooks.minimal();

        // WHEN
        saved = repository.save(book);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a game book is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final GameBook book;

        // GIVEN
        book = GameBooks.minimal();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new game book has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the game book title changes, then the original creation timestamp is preserved")
    @MinimalGameBook
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final GameBook book;
        final Instant  createdAt;

        // GIVEN
        book = GameBooks.titleChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(book.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the game book title changes, then the original creation timestamp is returned")
    @MinimalGameBook
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final GameBook book;
        final GameBook saved;
        final Instant  createdAt;

        // GIVEN
        book = GameBooks.titleChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(book.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(book);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the game book title changes, then the update timestamp is recorded")
    @MinimalGameBook
    void testSave_Existing_UpdateAudit() {
        final GameBook book;

        // GIVEN
        book = GameBooks.titleChange();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
