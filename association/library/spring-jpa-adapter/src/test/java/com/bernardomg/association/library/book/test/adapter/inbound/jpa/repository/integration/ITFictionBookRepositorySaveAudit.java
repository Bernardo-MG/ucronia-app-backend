
package com.bernardomg.association.library.book.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.book.adapter.inbound.jpa.repository.FictionBookSpringRepository;
import com.bernardomg.association.library.book.domain.model.FictionBook;
import com.bernardomg.association.library.book.domain.repository.FictionBookRepository;
import com.bernardomg.association.library.book.test.configuration.data.annotation.MinimalFictionBook;
import com.bernardomg.association.library.book.test.configuration.factory.FictionBooks;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaFictionBookRepository - save")
class ITFictionBookRepositorySaveAudit {

    @Autowired
    private FictionBookRepository       repository;

    @Autowired
    private FictionBookSpringRepository springRepository;

    @Test
    @DisplayName("When a fiction book is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final FictionBook book;
        final FictionBook saved;

        // GIVEN
        book = FictionBooks.minimal();

        // WHEN
        saved = repository.save(book);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a fiction book is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.minimal();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new fiction book has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the fiction book title changes, then the original creation timestamp is preserved")
    @MinimalFictionBook
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final FictionBook book;
        final Instant     createdAt;

        // GIVEN
        book = FictionBooks.titleChange();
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
    @DisplayName("When the fiction book title changes, then the original creation timestamp is returned")
    @MinimalFictionBook
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final FictionBook book;
        final FictionBook saved;
        final Instant     createdAt;

        // GIVEN
        book = FictionBooks.titleChange();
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
    @DisplayName("When the fiction book title changes, then the update timestamp is recorded")
    @MinimalFictionBook
    void testSave_Existing_UpdateAudit() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.titleChange();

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
