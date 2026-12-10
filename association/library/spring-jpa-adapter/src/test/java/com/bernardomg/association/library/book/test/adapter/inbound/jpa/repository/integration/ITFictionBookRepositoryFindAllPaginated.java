
package com.bernardomg.association.library.book.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.book.domain.filter.BookFilter;
import com.bernardomg.association.library.book.domain.model.FictionBook;
import com.bernardomg.association.library.book.domain.repository.FictionBookRepository;
import com.bernardomg.association.library.book.test.configuration.data.annotation.FullFictionBook;
import com.bernardomg.association.library.book.test.configuration.factory.BookFilters;
import com.bernardomg.association.library.book.test.configuration.factory.FictionBooks;
import com.bernardomg.association.library.lending.test.configuration.data.annotation.LentBookLending;
import com.bernardomg.association.library.lending.test.configuration.data.annotation.LentBookLendingHistory;
import com.bernardomg.association.library.lending.test.configuration.data.annotation.ReturnedBookLending;
import com.bernardomg.association.library.lending.test.configuration.data.annotation.ReturnedBookLendingHistory;
import com.bernardomg.association.profile.test.configuration.data.annotation.AlternativeProfile;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("FictionBookRepository - findAll")
class ITFictionBookRepositoryFindAllPaginated {

    @Autowired
    private FictionBookRepository repository;

    @Test
    @DisplayName("When there is a fiction book, then it is returned")
    @ValidProfile
    @FullFictionBook
    void testFindAll() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.all();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there is a fiction book, then it is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.full());
    }

    @Test
    @DisplayName("When there is a lent fiction book, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @FullFictionBook
    @LentBookLending
    void testFindAll_Lent() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.all();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there is a lent fiction book, then it is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.lent());
    }

    @Test
    @DisplayName("When there is a lent fiction book and it has history, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @AlternativeProfile
    @FullFictionBook
    @LentBookLendingHistory
    void testFindAll_Lent_WithHistory() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.all();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there is a lent fiction book and it has history, then it is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.lentHistory());
    }

    @Test
    @DisplayName("When there is no data, then nothing is returned")
    void testFindAll_NoData() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.all();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there is no data, then nothing is returned")
            .isEmpty();
    }

    @Test
    @DisplayName("When there is a returned fiction book, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @FullFictionBook
    @ReturnedBookLending
    void testFindAll_Returned() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.all();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there is a returned fiction book, then it is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.returned());
    }

    @Test
    @DisplayName("When there is a returned fiction book, then it is returned")
    @PositiveFeeType
    @ValidProfile
    @AlternativeProfile
    @FullFictionBook
    @ReturnedBookLendingHistory
    void testFindAll_Returned_WithHistory() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.all();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there is a returned fiction book, then it is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.returnedHistory());
    }

}
