
package com.bernardomg.association.guest.test.adapter.inbound.jpa.repository.integration;

import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.guest.domain.filter.GuestFilter;
import com.bernardomg.association.guest.domain.model.Guest;
import com.bernardomg.association.guest.domain.repository.GuestRepository;
import com.bernardomg.association.guest.test.configuration.data.annotation.MultipleGuests;
import com.bernardomg.association.guest.test.configuration.factory.Guests;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaGuestRepository - findAll")
@MultipleGuests
class ITGuestRepositoryFindAllSort {

    @Autowired
    private GuestRepository repository;

    @Test
    @DisplayName("When sorting in ascending order by first name, then it returns the ordered data")
    void testFindAll_FirstName_Asc() {
        final Page<Guest> guests;
        final Pagination  pagination;
        final Sorting     sorting;
        final GuestFilter filter;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = new Sorting(List.of(new Sorting.Property("firstName", Sorting.Direction.ASC)));
        filter = new GuestFilter(Optional.empty());

        // WHEN
        // FIXME: names should be sorted ignoring case
        guests = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(guests)
            .as("When sorting in ascending order by first name, then it returns the ordered data")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(List.of(Guests.forNumber(1), Guests.forNumber(2), Guests.forNumber(3), Guests.forNumber(4),
                Guests.forNumber(5)));
    }

    @Test
    @DisplayName("When sorting in descending order by first name, then it returns the ordered data")
    void testFindAll_FirstName_Desc() {
        final Page<Guest> guests;
        final Pagination  pagination;
        final Sorting     sorting;
        final GuestFilter filter;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = new Sorting(List.of(new Sorting.Property("firstName", Sorting.Direction.DESC)));
        filter = new GuestFilter(Optional.empty());

        // WHEN
        guests = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(guests)
            .as("When sorting in descending order by first name, then it returns the ordered data")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(List.of(Guests.forNumber(5), Guests.forNumber(4), Guests.forNumber(3), Guests.forNumber(2),
                Guests.forNumber(1)));
    }

    @Test
    @DisplayName("When sorting in ascending order by last name, then it returns the ordered data")
    void testFindAll_LastName_Asc() {
        final Page<Guest> guests;
        final Pagination  pagination;
        final Sorting     sorting;
        final GuestFilter filter;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = new Sorting(List.of(new Sorting.Property("lastName", Sorting.Direction.ASC)));
        filter = new GuestFilter(Optional.empty());

        // WHEN
        guests = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(guests)
            .as("When sorting in ascending order by last name, then it returns the ordered data")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(List.of(Guests.forNumber(1), Guests.forNumber(2), Guests.forNumber(3), Guests.forNumber(4),
                Guests.forNumber(5)));
    }

    @Test
    @DisplayName("When sorting in descending order by last name, then it returns the ordered data")
    void testFindAll_LastName_Desc() {
        final Page<Guest> guests;
        final Pagination  pagination;
        final Sorting     sorting;
        final GuestFilter filter;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = new Sorting(List.of(new Sorting.Property("lastName", Sorting.Direction.DESC)));
        filter = new GuestFilter(Optional.empty());

        // WHEN
        guests = repository.findAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(guests)
            .as("When sorting in descending order by last name, then it returns the ordered data")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(List.of(Guests.forNumber(5), Guests.forNumber(4), Guests.forNumber(3), Guests.forNumber(2),
                Guests.forNumber(1)));
    }

}
