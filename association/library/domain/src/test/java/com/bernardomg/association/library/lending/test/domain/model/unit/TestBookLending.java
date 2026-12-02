
package com.bernardomg.association.library.lending.test.domain.model.unit;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bernardomg.association.library.book.domain.model.Title;
import com.bernardomg.association.library.lending.domain.model.BookLending;
import com.bernardomg.association.library.lending.domain.model.BookLending.LentBook;

@DisplayName("BookLending - getDays")
class TestBookLending {

    public static final long   NUMBER     = 1L;

    public static final String SUBTITLE   = "Subtitle";

    public static final String SUPERTITLE = "Supertitle";

    public static final String TITLE      = "Title";

    @Test
    @DisplayName("When there is no return date, then the days are calculated")
    void testGetDays_NoReturnDate() {
        final long        days;
        final BookLending lending;
        final LentBook    book;
        final Title       title;

        // GIVEN
        title = new Title(SUPERTITLE, TITLE, SUBTITLE);
        book = new LentBook(NUMBER, title);
        lending = new BookLending(book, 0, Instant.now()
            .minus(1L, ChronoUnit.DAYS));

        // WHEN
        days = lending.getDays();

        // THEN
        Assertions.assertThat(days)
            .as("When there is no return date, then the days are calculated")
            .isEqualTo(2L);
    }

    @Test
    @DisplayName("When there is no return date and was lent today, then the days are calculated")
    void testGetDays_NoReturnDate_SameDay() {
        final long        days;
        final BookLending lending;
        final LentBook    book;
        final Title       title;

        // GIVEN
        title = new Title(SUPERTITLE, TITLE, SUBTITLE);
        book = new LentBook(NUMBER, title);
        lending = new BookLending(book, 0, Instant.now());

        // WHEN
        days = lending.getDays();

        // THEN
        Assertions.assertThat(days)
            .as("When there is no return date and was lent today, then the days are calculated")
            .isEqualTo(1L);
    }

    @Test
    @DisplayName("When the return date is the lending date, then the days are calculated")
    void testGetDays_ReturnedSameDay() {
        final long        days;
        final BookLending lending;
        final LentBook    book;
        final Title       title;

        // GIVEN
        title = new Title(SUPERTITLE, TITLE, SUBTITLE);
        book = new LentBook(NUMBER, title);
        lending = new BookLending(book, 0, Instant.now(), Optional.of(Instant.now()));

        // WHEN
        days = lending.getDays();

        // THEN
        Assertions.assertThat(days)
            .as("When the return date is the lending date, then the days are calculated")
            .isEqualTo(1L);
    }

    @Test
    @DisplayName("When there is a return date, then the days are calculated")
    void testGetDays_WithReturn() {
        final long        days;
        final BookLending lending;
        final LentBook    book;
        final Title       title;

        // GIVEN
        title = new Title(SUPERTITLE, TITLE, SUBTITLE);
        book = new LentBook(NUMBER, title);
        lending = new BookLending(book, 0, Instant.now()
            .minus(1L, ChronoUnit.DAYS),
            Optional.of(Instant.now()
                .plus(1L, ChronoUnit.DAYS)));

        // WHEN
        days = lending.getDays();

        // THEN
        Assertions.assertThat(days)
            .as("When there is a return date, then the days are calculated")
            .isEqualTo(3L);
    }

}
