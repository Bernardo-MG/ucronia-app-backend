
package com.bernardomg.association.library.book.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.book.domain.filter.BookFilter;
import com.bernardomg.association.library.book.domain.model.FictionBook;
import com.bernardomg.association.library.book.domain.repository.FictionBookRepository;
import com.bernardomg.association.library.book.test.configuration.data.annotation.FullFictionBook;
import com.bernardomg.association.library.book.test.configuration.factory.BookFilters;
import com.bernardomg.association.library.book.test.configuration.factory.FictionBooks;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("FictionBookRepository - findAll")
class ITFictionBookRepositoryFindAllFilter {

    @Autowired
    private FictionBookRepository repository;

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
        filter = BookFilters.title();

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
    @DisplayName("When filtering by partial title, then it is returned")
    @ValidProfile
    @FullFictionBook
    void testFindAll_PartialTitle() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.partialTitle();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When filtering by partial title, then it is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.full());
    }

    @Test
    @DisplayName("When filtering by subtitle, then it is returned")
    @ValidProfile
    @FullFictionBook
    void testFindAll_Subtitle() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.subtitle();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When filtering by subtitle, then it is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.full());
    }

    @Test
    @DisplayName("When filtering by supertitle, then it is returned")
    @ValidProfile
    @FullFictionBook
    void testFindAll_Supertitle() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.supertitle();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When filtering by supertitle, then it is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.full());
    }

    @Test
    @DisplayName("When filtering by title, then it is returned")
    @ValidProfile
    @FullFictionBook
    void testFindAll_Title() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.title();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When filtering by title, then it is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.full());
    }

    @Test
    @DisplayName("When filtering by a wrong title, then nothing is returned")
    @ValidProfile
    @FullFictionBook
    void testFindAll_WrongTitle() {
        final Page<FictionBook> books;
        final Pagination        pagination;
        final Sorting           sorting;
        final BookFilter        filter;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();
        filter = BookFilters.partialTitle();

        // WHEN
        books = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(books)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When filtering by a wrong title, then nothing is returned")
            .usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration.builder()
                .withIgnoredFieldsOfTypes(AuditDetails.class)
                .build())
            .containsExactly(FictionBooks.full());
    }

}
