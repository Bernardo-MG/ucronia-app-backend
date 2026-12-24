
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
import com.bernardomg.association.library.book.adapter.inbound.jpa.repository.BookSpringRepository;
import com.bernardomg.association.library.book.adapter.inbound.jpa.repository.FictionBookSpringRepository;
import com.bernardomg.association.library.book.domain.exception.MissingDonorException;
import com.bernardomg.association.library.book.domain.model.FictionBook;
import com.bernardomg.association.library.book.domain.repository.FictionBookRepository;
import com.bernardomg.association.library.book.test.configuration.data.annotation.FullFictionBook;
import com.bernardomg.association.library.book.test.configuration.data.annotation.MinimalFictionBook;
import com.bernardomg.association.library.book.test.configuration.factory.DonorConstants;
import com.bernardomg.association.library.book.test.configuration.factory.FictionBookEntities;
import com.bernardomg.association.library.book.test.configuration.factory.FictionBooks;
import com.bernardomg.association.library.publisher.adapter.inbound.jpa.model.PublisherEntity;
import com.bernardomg.association.library.publisher.domain.exception.MissingPublisherException;
import com.bernardomg.association.library.publisher.test.configuration.data.annotation.ValidPublisher;
import com.bernardomg.association.library.publisher.test.configuration.factory.PublisherConstants;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaFictionBookRepository - save")
class ITFictionBookRepositorySave {

    @Autowired
    private BookSpringRepository        bookSpringRepository;

    @Autowired
    private FictionBookRepository       repository;

    @Autowired
    private FictionBookSpringRepository springRepository;

    @Test
    @DisplayName("When there is an existing fiction book, and relationships are added, then it is persisted")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @MinimalFictionBook
    void testSave_Existing_AddRelationships_Persisted() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.full();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When there is an existing fiction book, and relationships are added, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id",
                    "audit", "authors.audit", "publishers.audit", "lendings.audit")
                .build())
            .contains(FictionBookEntities.full());
    }

    @Test
    @DisplayName("When there is an existing fiction book, and relationships are added, then it is returned")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @MinimalFictionBook
    void testSave_Existing_AddRelationships_Returned() {
        final FictionBook book;
        final FictionBook created;

        // GIVEN
        book = FictionBooks.full();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When there is an existing fiction book, and relationships are added, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
            .isEqualTo(FictionBooks.full());
    }

    @Test
    @DisplayName("When the book title is changed, then it is persisted")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @MinimalFictionBook
    void testSave_Existing_ChangeTitle_Persisted() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.titleChange();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the book title is changed, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id",
                    "audit")
                .build())
            .contains(FictionBookEntities.titleChange());
    }

    @Test
    @DisplayName("When the book title is changed, then it is returned")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    @MinimalFictionBook
    void testSave_Existing_ChangeTitle_Returned() {
        final FictionBook book;
        final FictionBook created;

        // GIVEN
        book = FictionBooks.titleChange();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When the book title is changed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(FictionBooks.titleChange());
    }

    @Test
    @DisplayName("When there is an existing fiction book, and relationships also already exist, then it is persisted")
    @ValidProfile
    @FullFictionBook
    void testSave_Existing_ExistingRelationships_Persisted() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.full();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When there is an existing fiction book, and relationships also already exist, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id",
                    "audit", "authors.audit", "publishers.audit", "lendings.audit")
                .build())
            .contains(FictionBookEntities.full());
    }

    @Test
    @DisplayName("When there is an existing fiction book, and relationships also already exist, then it is returned")
    @ValidProfile
    @FullFictionBook
    void testSave_Existing_ExistingRelationships_Returned() {
        final FictionBook book;
        final FictionBook created;

        // GIVEN
        book = FictionBooks.full();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When there is an existing fiction book, and relationships also already exist, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
            .isEqualTo(FictionBooks.full());
    }

    @Test
    @DisplayName("When there is an existing fiction book, and relationships are removed, then it is persisted")
    @ValidProfile
    @FullFictionBook
    void testSave_Existing_RemoveRelationships_Persisted() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.minimal();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When there is an existing fiction book, and relationships are removed, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "audit")
                .build())
            .contains(FictionBookEntities.minimal());
    }

    @Test
    @DisplayName("When there is an existing fiction book, and relationships are removed, then it is returned")
    @ValidProfile
    @FullFictionBook
    void testSave_Existing_RemoveRelationships_Returned() {
        final FictionBook book;
        final FictionBook created;

        // GIVEN
        book = FictionBooks.minimal();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When there is an existing fiction book, and relationships are removed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(FictionBooks.minimal());
    }

    @Test
    @DisplayName("When a fiction book with relationships is saved, then its relationships are persisted")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    void testSave_Full_Persisted() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.full();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When a fiction book with relationships is saved, then its relationships are persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id",
                    "audit", "authors.audit", "publishers.audit", "lendings.audit")
                .build())
            .containsExactly(FictionBookEntities.full());
    }

    @Test
    @DisplayName("When a fiction book with relationships is saved, then the saved fiction book is returned")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    void testSave_Full_Returned() {
        final FictionBook book;
        final FictionBook created;

        // GIVEN
        book = FictionBooks.full();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When a fiction book with relationships is saved, then the saved fiction book is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
            .isEqualTo(FictionBooks.full());
    }

    @Test
    @DisplayName("When the fiction book has an ISBN-13, then it is persisted")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    void testSave_Isbn13_Persisted() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.isbn13();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the fiction book has an ISBN-13, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "authors.id", "bookType.id", "donors.id", "gameSystem.id", "publishers.id",
                    "audit", "authors.audit", "publishers.audit", "lendings.audit")
                .build())
            .containsExactly(FictionBookEntities.isbn13());
    }

    @Test
    @DisplayName("When the fiction book has an ISBN-13, then it is returned")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    void testSave_Isbn13_Returned() {
        final FictionBook book;
        final FictionBook created;

        // GIVEN
        book = FictionBooks.isbn13();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When the fiction book has an ISBN-13, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
            .isEqualTo(FictionBooks.isbn13());
    }

    @Test
    @DisplayName("When there is an existing minimal fiction book, then it is persisted")
    @MinimalFictionBook
    void testSave_Minimal_Existing_Persisted() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.minimal();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When there is an existing minimal fiction book, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "audit")
                .build())
            .contains(FictionBookEntities.minimal());
    }

    @Test
    @DisplayName("When there is an existing minimal fiction book, then it is returned")
    @MinimalFictionBook
    void testSave_Minimal_Existing_Returned() {
        final FictionBook book;
        final FictionBook created;

        // GIVEN
        book = FictionBooks.minimal();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When there is an existing minimal fiction book, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(FictionBooks.minimal());
    }

    @Test
    @DisplayName("When the minimal fiction book is saved, then it is persisted")
    void testSave_Minimal_Persisted() {
        final FictionBook book;

        // GIVEN
        book = FictionBooks.minimal();

        // WHEN
        repository.save(book);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the minimal fiction book is saved, then it is persisted")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFields("id", "audit")
                .build())
            .containsExactly(FictionBookEntities.minimal());
    }

    @Test
    @DisplayName("When the minimal fiction book is saved, then it is returned")
    void testSave_Minimal_Returned() {
        final FictionBook book;
        final FictionBook created;

        // GIVEN
        book = FictionBooks.minimal();

        // WHEN
        created = repository.save(book);

        // THEN
        Assertions.assertThat(created)
            .as("When the minimal fiction book is saved, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(FictionBooks.minimal());
    }

    @Test
    @DisplayName("When the author is missing, then saving fails")
    @ValidProfile
    @ValidPublisher
    void testSave_MissingAuthor() {
        final FictionBook      book;
        final ThrowingCallable action;

        // GIVEN
        book = FictionBooks.full();

        // WHEN
        action = () -> repository.save(book);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing author is reported")
            .isInstanceOf(MissingAuthorException.class);
    }

    @Test
    @DisplayName("When the donor is missing, then saving fails")
    @ValidAuthor
    @ValidPublisher
    void testSave_MissingDonor() {
        final FictionBook      book;
        final ThrowingCallable action;

        // GIVEN
        book = FictionBooks.full();

        // WHEN
        action = () -> repository.save(book);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing donor is reported")
            .isInstanceOf(MissingDonorException.class);
    }

    @Test
    @DisplayName("When the publisher is missing, then saving fails")
    @ValidProfile
    @ValidAuthor
    void testSave_MissingPublisher() {
        final FictionBook      book;
        final ThrowingCallable action;

        // GIVEN
        book = FictionBooks.full();

        // WHEN
        action = () -> repository.save(book);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing publisher is reported")
            .isInstanceOf(MissingPublisherException.class);
    }

    @Test
    @DisplayName("When two fiction books share relationships, then both retain the relationships")
    @ValidProfile
    @ValidAuthor
    @ValidPublisher
    void testSave_SharedRelationships() {
        final FictionBook first;
        final FictionBook second;
        final Tuple       relationships;

        // GIVEN
        first = FictionBooks.toCreate();
        second = FictionBooks.toCreateIsbn13();
        relationships = Assertions.tuple(List.of(AuthorConstants.NUMBER), List.of(DonorConstants.NUMBER),
            List.of(PublisherConstants.NUMBER));

        // WHEN
        repository.save(first);
        repository.save(second);

        // THEN
        Assertions.assertThat(bookSpringRepository.findAll())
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
                    .toList())
            .containsExactly(relationships, relationships);
    }

}
