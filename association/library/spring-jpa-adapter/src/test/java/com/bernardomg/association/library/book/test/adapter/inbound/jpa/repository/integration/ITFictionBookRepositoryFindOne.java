
package com.bernardomg.association.library.book.test.adapter.inbound.jpa.repository.integration;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.book.domain.model.FictionBook;
import com.bernardomg.association.library.book.domain.repository.FictionBookRepository;
import com.bernardomg.association.library.book.test.configuration.data.annotation.DonationNoDateFictionBook;
import com.bernardomg.association.library.book.test.configuration.data.annotation.DonationNoDonorsFictionBook;
import com.bernardomg.association.library.book.test.configuration.data.annotation.FullFictionBook;
import com.bernardomg.association.library.book.test.configuration.data.annotation.MinimalFictionBook;
import com.bernardomg.association.library.book.test.configuration.factory.BookConstants;
import com.bernardomg.association.library.book.test.configuration.factory.FictionBooks;
import com.bernardomg.association.library.lending.test.configuration.data.annotation.LentBookLending;
import com.bernardomg.association.library.lending.test.configuration.data.annotation.LentBookLendingHistory;
import com.bernardomg.association.library.lending.test.configuration.data.annotation.ReturnedBookLending;
import com.bernardomg.association.library.lending.test.configuration.data.annotation.ReturnedBookLendingHistory;
import com.bernardomg.association.profile.test.configuration.data.annotation.AlternativeProfile;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("FictionBookRepository - findOne")
class ITFictionBookRepositoryFindOne {

    @Autowired
    private FictionBookRepository repository;

    @Test
    @DisplayName("When there is a fiction book and it has a donation without date, then it is returned")
    @ValidProfile
    @DonationNoDateFictionBook
    void testFindOne_DonationNoDate() {
        final Optional<FictionBook> book;

        // WHEN
        book = repository.findOne(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(book)
            .as("When there is a fiction book and it has a donation without date, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When there is a fiction book and it has a donation without date, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
                .isEqualTo(FictionBooks.donationNoDate()));
    }

    @Test
    @DisplayName("When there is a fiction book and it has a donation without donors, then it is returned")
    @DonationNoDonorsFictionBook
    void testFindOne_DonationNoDonors() {
        final Optional<FictionBook> book;

        // WHEN
        book = repository.findOne(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(book)
            .as("When there is a fiction book and it has a donation without donors, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When there is a fiction book and it has a donation without donors, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
                .isEqualTo(FictionBooks.donationNoDonors()));
    }

    @Test
    @DisplayName("When there is a full fiction book, then it is returned")
    @ValidProfile
    @FullFictionBook
    void testFindOne_Full() {
        final Optional<FictionBook> book;

        // WHEN
        book = repository.findOne(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(book)
            .as("When there is a full fiction book, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When there is a full fiction book, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
                .isEqualTo(FictionBooks.full()));
    }

    @Test
    @DisplayName("When there is a lent fiction book, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @FullFictionBook
    @LentBookLending
    void testFindOne_FullLent() {
        final Optional<FictionBook> book;

        // WHEN
        book = repository.findOne(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(book)
            .as("When there is a lent fiction book, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When there is a lent fiction book, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
                .isEqualTo(FictionBooks.lent()));
    }

    @Test
    @DisplayName("When there is a lent fiction book and it has history, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @AlternativeProfile
    @FullFictionBook
    @LentBookLendingHistory
    void testFindOne_Lent_History() {
        final Optional<FictionBook> book;

        // WHEN
        book = repository.findOne(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(book)
            .as("When there is a lent fiction book and it has history, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When there is a lent fiction book and it has history, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
                .isEqualTo(FictionBooks.lentHistory()));
    }

    @Test
    @DisplayName("When there is a minimal fiction book, then it is returned")
    @MinimalFictionBook
    void testFindOne_Minimal() {
        final Optional<FictionBook> book;

        // WHEN
        book = repository.findOne(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(book)
            .as("When there is a minimal fiction book, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When there is a minimal fiction book, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
                .isEqualTo(FictionBooks.minimal()));
    }

    @Test
    @DisplayName("When there is no data, then nothing is returned")
    void testFindOne_NoData() {
        final Optional<FictionBook> book;

        // WHEN
        book = repository.findOne(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(book)
            .as("When there is no data, then nothing is returned")
            .isEmpty();
    }

    @Test
    @DisplayName("When there is a returned fiction book, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @FullFictionBook
    @ReturnedBookLending
    void testFindOne_Returned() {
        final Optional<FictionBook> book;

        // WHEN
        book = repository.findOne(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(book)
            .as("When there is a returned fiction book, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When there is a returned fiction book, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
                .isEqualTo(FictionBooks.returned()));
    }

    @Test
    @DisplayName("When there is a returned fiction book with history, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @AlternativeProfile
    @FullFictionBook
    @ReturnedBookLendingHistory
    void testFindOne_Returned_History() {
        final Optional<FictionBook> book;

        // WHEN
        book = repository.findOne(BookConstants.NUMBER);

        // THEN
        Assertions.assertThat(book)
            .as("When there is a returned fiction book with history, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When there is a returned fiction book with history, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit", "authors.audit", "publishers.audit", "lendings.audit")
                .isEqualTo(FictionBooks.returnedHistory()));
    }

}
