
package com.bernardomg.association.library.booktype.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.booktype.adapter.inbound.jpa.repository.BookTypeSpringRepository;
import com.bernardomg.association.library.booktype.domain.model.BookType;
import com.bernardomg.association.library.booktype.domain.repository.BookTypeRepository;
import com.bernardomg.association.library.booktype.test.configuration.data.annotation.ValidBookType;
import com.bernardomg.association.library.booktype.test.configuration.factory.BookTypeEntities;
import com.bernardomg.association.library.booktype.test.configuration.factory.BookTypes;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaBookTypeRepository - save")
class ITBookTypeRepositorySave {

    @Autowired
    private BookTypeRepository       repository;

    @Autowired
    private BookTypeSpringRepository springRepository;

    @Test
    @DisplayName("When the book type name is changed, then it is persisted")
    @ValidBookType
    void testSave_NameChange_Persisted() {
        final BookType bookType;

        // GIVEN
        bookType = BookTypes.nameChange();

        // WHEN
        repository.save(bookType);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the book type name is changed, then it is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(BookTypeEntities.nameChange());
    }

    @Test
    @DisplayName("When the book type name is changed, then it is returned")
    @ValidBookType
    void testSave_NameChange_Returned() {
        final BookType bookType;
        final BookType created;

        // GIVEN
        bookType = BookTypes.nameChange();

        // WHEN
        created = repository.save(bookType);

        // THEN
        Assertions.assertThat(created)
            .as("When the book type name is changed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(BookTypes.nameChange());
    }

    @Test
    @DisplayName("When saving, then a book type is persisted")
    void testSave_Persisted() {
        final BookType bookType;

        // GIVEN
        bookType = BookTypes.valid();

        // WHEN
        repository.save(bookType);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When saving, then a book type is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(BookTypeEntities.valid());
    }

    @Test
    @DisplayName("When saving, then the persisted book type is returned")
    void testSave_Returned() {
        final BookType bookType;
        final BookType created;

        // GIVEN
        bookType = BookTypes.valid();

        // WHEN
        created = repository.save(bookType);

        // THEN
        Assertions.assertThat(created)
            .as("When saving, then the persisted book type is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(BookTypes.valid());
    }

}
