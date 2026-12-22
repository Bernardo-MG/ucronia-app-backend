
package com.bernardomg.association.library.author.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.author.adapter.inbound.jpa.repository.AuthorSpringRepository;
import com.bernardomg.association.library.author.domain.model.Author;
import com.bernardomg.association.library.author.domain.repository.AuthorRepository;
import com.bernardomg.association.library.author.test.configuration.data.annotation.ValidAuthor;
import com.bernardomg.association.library.author.test.configuration.factory.AuthorEntities;
import com.bernardomg.association.library.author.test.configuration.factory.Authors;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaAuthorRepository - save")
class ITAuthorRepositorySave {

    @Autowired
    private AuthorRepository       repository;

    @Autowired
    private AuthorSpringRepository springRepository;

    @Test
    @DisplayName("When an author is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final Author author;
        final Author saved;

        // GIVEN
        author = Authors.valid();

        // WHEN
        saved = repository.save(author);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is recorded")
            .isNotNull();
    }

    @Test
    @DisplayName("When an author is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final Author author;

        // GIVEN
        author = Authors.valid();

        // WHEN
        repository.save(author);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new author has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the author name is changed, then it is updated")
    @ValidAuthor
    void testSave_Existing_ChangeName_Persisted() {
        final Author author;

        // GIVEN
        author = Authors.nameChange();

        // WHEN
        repository.save(author);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the author name is changed, then it is updated")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(AuthorEntities.nameChange());
    }

    @Test
    @DisplayName("When the author name is changed, then it is returned")
    @ValidAuthor
    void testSave_Existing_ChangeName_Returned() {
        final Author author;
        final Author created;

        // GIVEN
        author = Authors.nameChange();

        // WHEN
        created = repository.save(author);

        // THEN
        Assertions.assertThat(created)
            .as("When the author name is changed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Authors.nameChange());
    }

    @Test
    @DisplayName("When the author name changes, then the original creation timestamp is preserved")
    @ValidAuthor
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Author  author;
        final Instant createdAt;

        // GIVEN
        author = Authors.nameChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(author.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(author);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the author name changes, then the original creation timestamp is returned")
    @ValidAuthor
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Author  author;
        final Author  saved;
        final Instant createdAt;

        // GIVEN
        author = Authors.nameChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(author.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(author);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the author name changes, then the update timestamp is recorded")
    @ValidAuthor
    void testSave_Existing_UpdateAudit() {
        final Author author;

        // GIVEN
        author = Authors.nameChange();

        // WHEN
        repository.save(author);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

    @Test
    @DisplayName("When saving, then an author is persisted")
    void testSave_Persisted() {
        final Author author;

        // GIVEN
        author = Authors.valid();

        // WHEN
        repository.save(author);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When saving, then an author is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(AuthorEntities.valid());
    }

    @Test
    @DisplayName("When saving, then the persisted author is returned")
    void testSave_Returned() {
        final Author author;
        final Author created;

        // GIVEN
        author = Authors.valid();

        // WHEN
        created = repository.save(author);

        // THEN
        Assertions.assertThat(created)
            .as("When saving, then the persisted author is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Authors.valid());
    }

}
