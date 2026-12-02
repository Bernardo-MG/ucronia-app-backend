
package com.bernardomg.association.library.lending.test.usecase.service.unit;

import static org.mockito.BDDMockito.given;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.library.book.domain.repository.BookRepository;
import com.bernardomg.association.library.lending.domain.model.BookLending;
import com.bernardomg.association.library.lending.domain.repository.BookLendingRepository;
import com.bernardomg.association.library.lending.test.configuration.factory.BookLendings;
import com.bernardomg.association.library.lending.usecase.service.DefaultBookLendingService;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultBookLendingService - getAll")
class TestBookLendingServiceGetAll {

    @Mock
    private BookLendingRepository     bookLendingRepository;

    @Mock
    private BookRepository            bookRepository;

    @InjectMocks
    private DefaultBookLendingService service;

    @Test
    @DisplayName("When there are lent books, then they are returned")
    void testGetAll() {
        final Pagination        pagination;
        final Sorting           sorting;
        final Page<BookLending> lendings;
        final Page<BookLending> existing;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();

        existing = new Page<>(List.of(BookLendings.lent()), 0, 0, 0, 0, 0, false, false, sorting);
        given(bookLendingRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        lendings = service.getAll(pagination, sorting);

        // THEN
        Assertions.assertThat(lendings)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there are lent books, then they are returned")
            .containsExactly(BookLendings.lent());
    }

    @Test
    @DisplayName("When there is no data, then nothing is returned")
    void testGetAll_NoData() {
        final Pagination        pagination;
        final Sorting           sorting;
        final Page<BookLending> lendings;
        final Page<BookLending> existing;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();

        existing = new Page<>(List.of(), 0, 0, 0, 0, 0, false, false, sorting);
        given(bookLendingRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        lendings = service.getAll(pagination, sorting);

        // THEN
        Assertions.assertThat(lendings)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there is no data, then nothing is returned")
            .isEmpty();
    }

}
