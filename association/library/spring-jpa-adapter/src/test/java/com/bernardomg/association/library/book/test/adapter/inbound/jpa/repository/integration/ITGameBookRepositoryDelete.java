
package com.bernardomg.association.library.book.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.author.adapter.inbound.jpa.repository.AuthorSpringRepository;
import com.bernardomg.association.library.book.adapter.inbound.jpa.repository.GameBookSpringRepository;
import com.bernardomg.association.library.book.domain.repository.GameBookRepository;
import com.bernardomg.association.library.book.test.configuration.data.annotation.FullGameBook;
import com.bernardomg.association.library.book.test.configuration.factory.BookConstants;
import com.bernardomg.association.library.booktype.adapter.inbound.jpa.repository.BookTypeSpringRepository;
import com.bernardomg.association.library.gamesystem.adapter.inbound.jpa.repository.GameSystemSpringRepository;
import com.bernardomg.association.library.publisher.adapter.inbound.jpa.repository.PublisherSpringRepository;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("GameBookRepository - delete")
class ITGameBookRepositoryDelete {

    @Autowired
    private AuthorSpringRepository     authorSpringRepository;

    @Autowired
    private BookTypeSpringRepository   bookTypeSpringRepository;

    @Autowired
    private GameSystemSpringRepository gameSystemSpringRepository;

    @Autowired
    private PublisherSpringRepository  publisherSpringRepository;

    @Autowired
    private GameBookRepository         repository;

    @Autowired
    private GameBookSpringRepository   springRepository;

    @Test
    @DisplayName("When the game book exists, then it is deleted")
    @ValidProfile
    @FullGameBook
    void testDelete() {
        // WHEN
        repository.delete(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(springRepository.count())
            .as("When the game book exists, then it is deleted")
            .isZero();
    }

    @Test
    @DisplayName("When there is no data, then nothing is deleted")
    void testDelete_NoData() {
        // WHEN
        repository.delete(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(springRepository.count())
            .as("When there is no data, then nothing is deleted")
            .isZero();
    }

    @Test
    @DisplayName("When the game book is deleted, then the related entities are kept")
    @ValidProfile
    @FullGameBook
    void testDelete_Relationships() {
        // WHEN
        repository.delete(BookConstants.NUMBER);

        // THEN
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(authorSpringRepository.count())
                .as("When the game book is deleted, then the related entities are kept")
                .isNotZero();
            softly.assertThat(bookTypeSpringRepository.count())
                .as("When the game book is deleted, then the related entities are kept")
                .isNotZero();
            softly.assertThat(gameSystemSpringRepository.count())
                .as("When the game book is deleted, then the related entities are kept")
                .isNotZero();
            softly.assertThat(publisherSpringRepository.count())
                .as("When the game book is deleted, then the related entities are kept")
                .isNotZero();
        });
    }

}
