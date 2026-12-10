
package com.bernardomg.association.profile.test.usecase.service.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.assertArg;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.profile.domain.model.ContactMethod;
import com.bernardomg.association.profile.domain.repository.ContactMethodRepository;
import com.bernardomg.association.profile.test.configuration.factory.ContactMethods;
import com.bernardomg.association.profile.usecase.service.DefaultContactMethodService;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.pagination.domain.Sorting.Property;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultContactMethodService - getAll")
class TestContactMethodServiceGetAll {

    @Mock
    private ContactMethodRepository     ContactMethodRepository;

    @InjectMocks
    private DefaultContactMethodService service;

    @Test
    @DisplayName("When there is no data, then it returns nothing")
    void testGetAll_NoData() {
        final Page<ContactMethod> contactMethods;
        final Page<ContactMethod> existing;
        final Pagination          pagination;
        final Sorting             sorting;

        // GIVEN
        pagination = new Pagination(1, 100);
        sorting = Sorting.unsorted();

        existing = new Page<>(List.of(), 0, 0, 0, 0, 0, false, false, sorting);
        given(ContactMethodRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        contactMethods = service.getAll(pagination, sorting);

        // THEN
        Assertions.assertThat(contactMethods)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there is no data, then it returns nothing")
            .isEmpty();
    }

    @Test
    @DisplayName("When getting all the ContactMethods, then it returns all the ContactMethods")
    void testGetAll_ReturnsData() {
        final Page<ContactMethod> contactMethods;
        final Page<ContactMethod> existing;
        final Pagination          pagination;
        final Sorting             sorting;

        // GIVEN
        pagination = new Pagination(1, 100);
        sorting = Sorting.unsorted();

        existing = new Page<>(List.of(ContactMethods.email()), 0, 0, 0, 0, 0, false, false, sorting);
        given(ContactMethodRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        contactMethods = service.getAll(pagination, sorting);

        // THEN
        Assertions.assertThat(contactMethods)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When getting all the ContactMethods, then it returns all the ContactMethods")
            .containsExactly(ContactMethods.email());
    }

    @Test
    @DisplayName("When sorting ascending by first name, and applying pagination, then it is corrected to the valid fields")
    void testGetAll_Sort_Paged_Asc_FirstName() {
        final Pagination          pagination;
        final Page<ContactMethod> existing;
        final Sorting             sorting;

        // GIVEN
        pagination = new Pagination(1, 100);
        sorting = Sorting.asc("firstName");

        existing = new Page<>(List.of(ContactMethods.email()), 0, 0, 0, 0, 0, false, false, sorting);
        given(ContactMethodRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        service.getAll(pagination, sorting);

        // THEN
        verify(ContactMethodRepository).findAll(eq(pagination), assertArg(s -> assertThat(s).as(
            "When sorting ascending by first name, and applying pagination, then it is corrected to the valid fields")
            .as("When sorting ascending by first name, and applying pagination, then it is corrected to the valid fields")
            .extracting(Sorting::properties)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .containsExactly(Property.asc("firstName"))));
    }

    @Test
    @DisplayName("When sorting descending by first name, and applying pagination, then it is corrected to the valid fields")
    void testGetAll_Sort_Paged_Desc_FirstName() {
        final Pagination          pagination;
        final Sorting             sorting;
        final Page<ContactMethod> existing;

        // GIVEN
        pagination = new Pagination(1, 100);
        sorting = Sorting.desc("firstName");

        existing = new Page<>(List.of(ContactMethods.email()), 0, 0, 0, 0, 0, false, false, sorting);
        given(ContactMethodRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        service.getAll(pagination, sorting);

        // THEN
        verify(ContactMethodRepository).findAll(eq(pagination), assertArg(s -> assertThat(s).as(
            "When sorting descending by first name, and applying pagination, then it is corrected to the valid fields")
            .as("When sorting descending by first name, and applying pagination, then it is corrected to the valid fields")
            .extracting(Sorting::properties)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .containsExactly(Property.desc("firstName"))));
    }

}
