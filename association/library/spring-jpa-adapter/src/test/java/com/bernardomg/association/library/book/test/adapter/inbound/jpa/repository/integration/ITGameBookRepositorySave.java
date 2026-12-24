
package com.bernardomg.association.library.book.test.adapter.inbound.jpa.repository.integration;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.author.adapter.inbound.jpa.model.AuthorEntity;
import com.bernardomg.association.library.author.domain.exception.MissingAuthorException;
import com.bernardomg.association.library.author.test.configuration.data.annotation.ValidAuthor;
import com.bernardomg.association.library.author.test.configuration.factory.AuthorConstants;
import com.bernardomg.association.library.book.adapter.inbound.jpa.model.DonorEntity;
import com.bernardomg.association.library.book.adapter.inbound.jpa.repository.GameBookSpringRepository;
import com.bernardomg.association.library.book.domain.exception.MissingDonorException;
import com.bernardomg.association.library.book.domain.model.GameBook;
import com.bernardomg.association.library.book.domain.repository.GameBookRepository;
import com.bernardomg.association.library.book.test.configuration.data.annotation.FullGameBook;
import com.bernardomg.association.library.book.test.configuration.data.annotation.MinimalGameBook;
import com.bernardomg.association.library.book.test.configuration.factory.DonorConstants;
import com.bernardomg.association.library.book.test.configuration.factory.GameBookEntities;
import com.bernardomg.association.library.book.test.configuration.factory.GameBooks;
import com.bernardomg.association.library.booktype.domain.exception.MissingBookTypeException;
import com.bernardomg.association.library.booktype.test.configuration.data.annotation.ValidBookType;
import com.bernardomg.association.library.booktype.test.configuration.factory.BookTypeConstants;
import com.bernardomg.association.library.gamesystem.domain.exception.MissingGameSystemException;
import com.bernardomg.association.library.gamesystem.test.configuration.data.annotation.ValidGameSystem;
import com.bernardomg.association.library.gamesystem.test.configuration.factory.GameSystemConstants;
import com.bernardomg.association.library.publisher.adapter.inbound.jpa.model.PublisherEntity;
import com.bernardomg.association.library.publisher.domain.exception.MissingPublisherException;
import com.bernardomg.association.library.publisher.test.configuration.data.annotation.ValidPublisher;
import com.bernardomg.association.library.publisher.test.configuration.factory.PublisherConstants;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaGameBookRepository - save")
class ITGameBookRepositorySave {

    @Autowired
    private GameBookRepository       repository;

    @Autowired
    private GameBookSpringRepository springRepository;

    @Test
    @DisplayName("When there is an existing game book, and relationships are added, then it is persisted")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    @MinimalGameBook
    void testSave_Existing_AddRelationships_Persisted() {
        final GameBook book;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When there is an existing game book, and relationships are added, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditMetadata.class)
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id")
                .build())
            .contains(GameBookEntities.full());
    }

    @Test
    @DisplayName("When there is an existing game book, and relationships are added, then it is returned")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    @MinimalGameBook
    void testSave_Existing_AddRelationships_Returned() {
        final GameBook book;
        final GameBook created;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When there is an existing game book, and relationships are added, then it is returned")
            .usingRecursiveComparison()
            .ignoringFieldsOfTypes(AuditDetails.class)
            .isEqualTo(GameBooks.full());
    }

    @Test
    @DisplayName("When changing the book title, then it is persisted")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    @MinimalGameBook
    void testSave_Existing_ChangeTitle_Persisted() {
        final GameBook book;

        // GIVEN
        book = GameBooks.titleChange();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When changing the book title, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id",
                    "audit")
                .build())
            .contains(GameBookEntities.titleChange());
    }

    @Test
    @DisplayName("When changing the book title, then it is returned")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    @MinimalGameBook
    void testSave_Existing_ChangeTitle_Returned() {
        final GameBook book;
        final GameBook created;

        // GIVEN
        book = GameBooks.titleChange();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When changing the book title, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(GameBooks.titleChange());
    }

    @Test
    @DisplayName("When there is an existing game book, and relationships also already exist, then it is persisted")
    @ValidProfile
    @FullGameBook
    void testSave_Existing_ExistingRelationships_Persisted() {
        final GameBook book;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When there is an existing game book, and relationships also already exist, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditMetadata.class)
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id")
                .build())
            .contains(GameBookEntities.full());
    }

    @Test
    @DisplayName("When there is an existing game book, and relationships also already exist, then it is returned")
    @ValidProfile
    @FullGameBook
    void testSave_Existing_ExistingRelationships_Returned() {
        final GameBook book;
        final GameBook created;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When there is an existing game book, and relationships also already exist, then it is returned")
            .usingRecursiveComparison()
            .ignoringFieldsOfTypes(AuditDetails.class)
            .isEqualTo(GameBooks.full());
    }

    @Test
    @DisplayName("When there is an existing game book, and relationships are removed, then it is persisted")
    @ValidProfile
    @FullGameBook
    void testSave_Existing_RemoveRelationships_Persisted() {
        final GameBook book;

        // GIVEN
        book = GameBooks.minimal();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When there is an existing game book, and relationships are removed, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "audit")
                .build())
            .contains(GameBookEntities.minimal());
    }

    @Test
    @DisplayName("When there is an existing game book, and relationships are removed, then it is returned")
    @ValidProfile
    @FullGameBook
    void testSave_Existing_RemoveRelationships_Returned() {
        final GameBook book;
        final GameBook created;

        // GIVEN
        book = GameBooks.minimal();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When there is an existing game book, and relationships are removed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(GameBooks.minimal());
    }

    @Test
    @DisplayName("When a game book with relationships is saved, then its relationships are persisted")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    void testSave_Full_Persisted() {
        final GameBook book;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When a game book with relationships is saved, then its relationships are persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditMetadata.class)
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id")
                .build())
            .containsExactly(GameBookEntities.full());
    }

    @Test
    @DisplayName("When a game book with relationships is saved, then the saved game book is returned")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    void testSave_Full_Returned() {
        final GameBook book;
        final GameBook created;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When a game book with relationships is saved, then the saved game book is returned")
            .usingRecursiveComparison()
            .ignoringFieldsOfTypes(AuditDetails.class)
            .isEqualTo(GameBooks.full());
    }

    @Test
    @DisplayName("When the game book has an ISBN-13, then it is persisted")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    void testSave_Isbn13_Persisted() {
        final GameBook book;

        // GIVEN
        book = GameBooks.isbn13();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the game book has an ISBN-13, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditMetadata.class)
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id")
                .build())
            .containsExactly(GameBookEntities.isbn13());
    }

    @Test
    @DisplayName("When the game book has an ISBN-13, then it is returned")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    void testSave_Isbn13_Returned() {
        final GameBook book;
        final GameBook created;

        // GIVEN
        book = GameBooks.isbn13();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When the game book has an ISBN-13, then it is returned")
            .usingRecursiveComparison()
            .ignoringFieldsOfTypes(AuditDetails.class)
            .isEqualTo(GameBooks.isbn13());
    }

    @Test
    @DisplayName("When there is an existing minimal game book, then it is persisted")
    @MinimalGameBook
    void testSave_Minimal_Existing_Persisted() {
        final GameBook book;

        // GIVEN
        book = GameBooks.minimal();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When there is an existing minimal game book, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "audit")
                .build())
            .contains(GameBookEntities.minimal());
    }

    @Test
    @DisplayName("When there is an existing minimal game book, then it is returned")
    @MinimalGameBook
    void testSave_Minimal_Existing_Returned() {
        final GameBook book;
        final GameBook created;

        // GIVEN
        book = GameBooks.minimal();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When there is an existing minimal game book, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(GameBooks.minimal());
    }

    @Test
    @DisplayName("When the minimal game book is saved, then it is persisted")
    void testSave_Minimal_Persisted() {
        final GameBook book;

        // GIVEN
        book = GameBooks.minimal();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the minimal game book is saved, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "audit")
                .build())
            .containsExactly(GameBookEntities.minimal());
    }

    @Test
    @DisplayName("When the minimal game book is saved, then it is returned")
    void testSave_Minimal_Returned() {
        final GameBook book;
        final GameBook created;

        // GIVEN
        book = GameBooks.minimal();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When the minimal game book is saved, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(GameBooks.minimal());
    }

    @Test
    @DisplayName("When the author is missing, then saving fails")
    @ValidProfile
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    void testSave_MissingAuthor() {
        final GameBook         book;
        final ThrowingCallable action;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        action = () -> repository.save(book);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing author is reported")
            .isInstanceOf(MissingAuthorException.class);
    }

    @Test
    @DisplayName("When the book type is missing, then saving fails")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidGameSystem
    void testSave_MissingBookType() {
        final GameBook         book;
        final ThrowingCallable action;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        action = () -> repository.save(book);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing book type is reported")
            .isInstanceOf(MissingBookTypeException.class);
    }

    @Test
    @DisplayName("When the donor is missing, then saving fails")
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    void testSave_MissingDonor() {
        final GameBook         book;
        final ThrowingCallable action;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        action = () -> repository.save(book);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing donor is reported")
            .isInstanceOf(MissingDonorException.class);
    }

    @Test
    @DisplayName("When the game system is missing, then saving fails")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    void testSave_MissingGameSystem() {
        final GameBook         book;
        final ThrowingCallable action;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        action = () -> repository.save(book);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing game system is reported")
            .isInstanceOf(MissingGameSystemException.class);
    }

    @Test
    @DisplayName("When the publisher is missing, then saving fails")
    @ValidProfile
    @ValidAuthor
    @ValidBookType
    @ValidGameSystem
    void testSave_MissingPublisher() {
        final GameBook         book;
        final ThrowingCallable action;

        // GIVEN
        book = GameBooks.full();

        // WHEN
        action = () -> repository.save(book);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing publisher is reported")
            .isInstanceOf(MissingPublisherException.class);
    }

    @Test
    @DisplayName("When two game books share relationships, then both retain the relationships")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @ValidBookType
    @ValidGameSystem
    void testSave_SharedRelationships() {
        final GameBook first;
        final GameBook second;
        final Tuple    relationships;

        // GIVEN
        first = GameBooks.toCreate();
        second = GameBooks.toCreateIsbn13();
        relationships = Assertions.tuple(List.of(AuthorConstants.NUMBER), List.of(DonorConstants.NUMBER),
            List.of(PublisherConstants.NUMBER), BookTypeConstants.NUMBER, GameSystemConstants.NUMBER);

        // WHEN
        repository.save(first);
        repository.save(second);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("Both persisted books retain the shared relationships")
            .extracting(entity -> entity.getAuthors()
                .stream()
                .map(AuthorEntity::getNumber)
                .toList(),
                entity -> entity.getDonors()
                    .stream()
                    .map(DonorEntity::getNumber)
                    .toList(),
                entity -> entity.getPublishers()
                    .stream()
                    .map(PublisherEntity::getNumber)
                    .toList(),
                entity -> entity.getBookType()
                    .getNumber(),
                entity -> entity.getGameSystem()
                    .getNumber())
            .containsExactly(relationships, relationships);
    }

}
