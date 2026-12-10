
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

import com.bernardomg.association.profile.domain.filter.ProfileFilter;
import com.bernardomg.association.profile.domain.model.Profile;
import com.bernardomg.association.profile.domain.repository.ContactMethodRepository;
import com.bernardomg.association.profile.domain.repository.ProfileRepository;
import com.bernardomg.association.profile.test.configuration.factory.ProfileQueries;
import com.bernardomg.association.profile.test.configuration.factory.Profiles;
import com.bernardomg.association.profile.usecase.service.DefaultProfileService;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.pagination.domain.Sorting.Property;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultProfileService - getAll")
class TestProfileServiceGetAll {

    @Mock
    private ContactMethodRepository contactMethodRepository;

    @Mock
    private ProfileRepository       profileRepository;

    @InjectMocks
    private DefaultProfileService   service;

    @Test
    @DisplayName("When there is no data, then it returns nothing")
    void testGetAll_NoData() {
        final Page<Profile> profiles;
        final Page<Profile> existing;
        final Pagination    pagination;
        final Sorting       sorting;
        final ProfileFilter filter;

        // GIVEN
        pagination = new Pagination(1, 100);
        sorting = Sorting.unsorted();
        filter = ProfileQueries.empty();

        existing = new Page<>(List.of(), 0, 0, 0, 0, 0, false, false, sorting);
        given(profileRepository.findAll(filter, pagination, sorting)).willReturn(existing);

        // WHEN
        profiles = service.getAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(profiles)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When there is no data, then it returns nothing")
            .isEmpty();
    }

    @Test
    @DisplayName("When getting all the profiles, then it returns all the profiles")
    void testGetAll_ReturnsData() {
        final Page<Profile> profiles;
        final Page<Profile> existing;
        final Pagination    pagination;
        final Sorting       sorting;
        final ProfileFilter filter;

        // GIVEN
        pagination = new Pagination(1, 100);
        sorting = Sorting.unsorted();
        filter = ProfileQueries.empty();

        existing = new Page<>(List.of(Profiles.valid()), 0, 0, 0, 0, 0, false, false, sorting);
        given(profileRepository.findAll(filter, pagination, sorting)).willReturn(existing);

        // WHEN
        profiles = service.getAll(filter, pagination, sorting);

        // THEN
        Assertions.assertThat(profiles)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("When getting all the profiles, then it returns all the profiles")
            .containsExactly(Profiles.valid());
    }

    @Test
    @DisplayName("When sorting ascending by first name, and applying pagination, then it is corrected to the valid fields")
    void testGetAll_Sort_Paged_Asc_FirstName() {
        final Pagination    pagination;
        final Sorting       sorting;
        final ProfileFilter filter;
        final Page<Profile> existing;

        // GIVEN
        pagination = new Pagination(1, 100);
        sorting = Sorting.asc("firstName");
        filter = ProfileQueries.empty();

        existing = new Page<>(List.of(Profiles.valid()), 0, 0, 0, 0, 0, false, false, sorting);
        given(profileRepository.findAll(filter, pagination, sorting)).willReturn(existing);

        // WHEN
        service.getAll(filter, pagination, sorting);

        // THEN
        verify(profileRepository).findAll(eq(filter), eq(pagination), assertArg(s -> assertThat(s).as(
            "When sorting ascending by first name, and applying pagination, then it is corrected to the valid fields")
            .as("When sorting ascending by first name, and applying pagination, then it is corrected to the valid fields")
            .extracting(Sorting::properties)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .containsExactly(Property.asc("firstName"))));
    }

    @Test
    @DisplayName("When sorting descending by first name, and applying pagination, then it is corrected to the valid fields")
    void testGetAll_Sort_Paged_Desc_FirstName() {
        final Pagination    pagination;
        final Sorting       sorting;
        final Page<Profile> existing;
        final ProfileFilter filter;

        // GIVEN
        pagination = new Pagination(1, 100);
        sorting = Sorting.desc("firstName");
        filter = ProfileQueries.empty();

        existing = new Page<>(List.of(Profiles.valid()), 0, 0, 0, 0, 0, false, false, sorting);
        given(profileRepository.findAll(filter, pagination, sorting)).willReturn(existing);

        // WHEN
        service.getAll(filter, pagination, sorting);

        // THEN
        verify(profileRepository).findAll(eq(filter), eq(pagination), assertArg(s -> assertThat(s).as(
            "When sorting descending by first name, and applying pagination, then it is corrected to the valid fields")
            .as("When sorting descending by first name, and applying pagination, then it is corrected to the valid fields")
            .extracting(Sorting::properties)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .containsExactly(Property.desc("firstName"))));
    }

}
