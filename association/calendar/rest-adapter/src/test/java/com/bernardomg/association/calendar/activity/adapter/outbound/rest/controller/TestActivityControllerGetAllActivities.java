
package com.bernardomg.association.calendar.activity.adapter.outbound.rest.controller;

import static com.bernardomg.testing.mvc.MockMvcBuilder.standalone;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.bernardomg.association.calendar.activity.adapter.outbound.rest.security.ActivityVisibilityAuthorizer;
import com.bernardomg.association.calendar.activity.domain.filter.ActivityFilter;
import com.bernardomg.association.calendar.activity.test.configuration.factory.Activities;
import com.bernardomg.association.calendar.activity.usecase.service.ActivityService;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;

@ExtendWith(MockitoExtension.class)
@DisplayName("ActivityController - getAllActivities")
class TestActivityControllerGetAllActivities {

    @InjectMocks
    private ActivityController           controller;

    private MockMvc                      mockMvc;

    @Mock
    private ActivityService              service;

    @Mock
    private ActivityVisibilityAuthorizer visibilityAuthorizer;

    @BeforeEach
    void setUp() {
        mockMvc = standalone(controller).build();
    }

    @Test
    @DisplayName("When there are activities, then they are returned")
    void testGetAllActivities() throws Exception {
        // GIVEN
        given(visibilityAuthorizer.getReadAccess()).willReturn(Optional.of(CalendarVisibility.PUBLIC));
        given(service.getAll(
            eq(new ActivityFilter(Optional.empty(), Optional.empty(), Optional.of(CalendarVisibility.PUBLIC))),
            eq(new Pagination(1, 10)), any())).willReturn(
                new Page<>(List.of(Activities.singleDay()), 1, 1, 0, 0, 0, false, false, Sorting.unsorted()));

        // WHEN
        mockMvc.perform(get("/activity").param("page", "1")
            .param("size", "10")
            .contentType(MediaType.APPLICATION_JSON))
            // THEN
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content", hasSize(1)));
    }

}
