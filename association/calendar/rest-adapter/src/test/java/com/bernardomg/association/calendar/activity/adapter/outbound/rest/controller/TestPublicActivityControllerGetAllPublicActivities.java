
package com.bernardomg.association.calendar.activity.adapter.outbound.rest.controller;

import static com.bernardomg.testing.mvc.MockMvcBuilder.standalone;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.bernardomg.association.calendar.activity.adapter.outbound.rest.security.ActivityVisibilityAuthorizer;
import com.bernardomg.association.calendar.activity.domain.filter.PublicActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.activity.test.configuration.factory.PublicActivities;
import com.bernardomg.association.calendar.activity.usecase.service.PublicActivityService;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("PublicActivityController - getAllPublicActivities")
class TestPublicActivityControllerGetAllPublicActivities {

    @InjectMocks
    private PublicActivityController     controller;

    private MockMvc                      mockMvc;

    @Mock
    private PublicActivityService        service;

    @Mock
    private ActivityVisibilityAuthorizer visibilityAuthorizer;

    @BeforeEach
    void setUp() {
        mockMvc = standalone(controller).build();
    }

    @ParameterizedTest(name = "Visibility: {0}")
    @EnumSource(CalendarVisibility.class)
    @DisplayName("When an activity is read through the public endpoint, then audit information is omitted")
    void testGetAllPublicActivities_AuditOmitted(final CalendarVisibility visibility) throws Exception {
        final PublicActivity activity;
        final MvcResult      response;
        final JsonNode       json;

        // GIVEN
        activity = PublicActivities.publicActivity();
        given(visibilityAuthorizer.getReadAccess()).willReturn(visibility);
        given(service.getAll(eq(new PublicActivityFilter(Optional.empty(), Optional.empty(), visibility)),
            eq(new Pagination(1, 10)), any()))
                .willReturn(new Page<>(List.of(activity), 1, 1, 1, 1, 1, true, true, Sorting.unsorted()));

        // WHEN
        response = mockMvc.perform(get("/activity/public").param("page", "1")
            .param("size", "10")
            .contentType(MediaType.APPLICATION_JSON))
            .andReturn();

        // THEN
        json = new ObjectMapper().readTree(response.getResponse()
            .getContentAsString());

        Assertions.assertThat(json.get("content"))
            .as("The single public activity contains no audit property")
            .singleElement()
            .extracting(node -> node.has("audit"))
            .isEqualTo(false);
    }

    @Test
    @DisplayName("When a visible activity is read through the public endpoint, then it is returned")
    void testGetAllPublicActivities_Returned() throws Exception {
        final CalendarVisibility visibility;
        final PublicActivity     activity;
        final MvcResult          response;
        final JsonNode           json;

        // GIVEN
        visibility = CalendarVisibility.PUBLIC;
        activity = PublicActivities.publicActivity();
        given(visibilityAuthorizer.getReadAccess()).willReturn(visibility);
        given(service.getAll(eq(new PublicActivityFilter(Optional.empty(), Optional.empty(), visibility)),
            eq(new Pagination(1, 10)), any()))
                .willReturn(new Page<>(List.of(activity), 1, 1, 1, 1, 1, true, true, Sorting.unsorted()));

        // WHEN
        response = mockMvc.perform(get("/activity/public").param("page", "1")
            .param("size", "10")
            .contentType(MediaType.APPLICATION_JSON))
            .andReturn();

        // THEN
        json = new ObjectMapper().readTree(response.getResponse()
            .getContentAsString());

        Assertions.assertThat(json.get("content"))
            .as("The public response contains only the requested activity")
            .singleElement()
            .extracting(node -> node.get("number")
                .asLong())
            .isEqualTo(activity.number());
    }

}
