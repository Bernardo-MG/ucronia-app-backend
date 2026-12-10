
package com.bernardomg.association.library.author.test.usecase.service.unit;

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

import com.bernardomg.association.library.author.domain.model.Author;
import com.bernardomg.association.library.author.domain.repository.AuthorRepository;
import com.bernardomg.association.library.author.test.configuration.factory.Authors;
import com.bernardomg.association.library.author.usecase.service.DefaultAuthorService;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultAuthorService - getAll")
class TestAuthorServiceGetAll {

    @Mock
    private AuthorRepository     authorRepository;

    @InjectMocks
    private DefaultAuthorService service;

    @Test
    @DisplayName("When there are authors, then they are returned")
    void testGetAll() {
        final Pagination   pagination;
        final Sorting      sorting;
        final Page<Author> authors;
        final Page<Author> existing;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();

        existing = new Page<>(List.of(Authors.valid()), 0, 0, 0, 0, 0, false, false, sorting);
        given(authorRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        authors = service.getAll(pagination, sorting);

        // THEN
        Assertions.assertThat(authors)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there are authors, then they are returned")
            .containsExactly(Authors.valid());
    }

    @Test
    @DisplayName("When there are no authors, then nothing is returned")
    void testGetAll_NoData() {
        final Pagination   pagination;
        final Sorting      sorting;
        final Page<Author> authors;
        final Page<Author> existing;

        // GIVEN
        pagination = new Pagination(1, 20);
        sorting = Sorting.unsorted();

        existing = new Page<>(List.of(), 0, 0, 0, 0, 0, false, false, sorting);
        given(authorRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        authors = service.getAll(pagination, sorting);

        // THEN
        Assertions.assertThat(authors)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there are no authors, then nothing is returned")
            .isEmpty();
    }

}
