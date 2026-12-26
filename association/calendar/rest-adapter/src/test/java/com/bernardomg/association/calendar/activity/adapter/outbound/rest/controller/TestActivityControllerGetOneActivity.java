
package com.bernardomg.association.calendar.activity.adapter.outbound.rest.controller;

import static com.bernardomg.testing.mvc.MockMvcBuilder.standalone;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.bernardomg.association.calendar.activity.domain.model.Activity;
import com.bernardomg.association.calendar.activity.test.configuration.factory.Activities;
import com.bernardomg.association.calendar.activity.usecase.service.ActivityService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("ActivityController - getOneActivity")
class TestActivityControllerGetOneActivity {

    @InjectMocks
    private ActivityController controller;

    private MockMvc            mockMvc;

    @Mock
    private ActivityService    service;

    @BeforeEach
    void setUp() {
        mockMvc = standalone(controller).build();
    }

    @Test
    @DisplayName("When the activity exists, then it is returned")
    void testGetOneActivity() throws Exception {
        // GIVEN
        given(service.getOne(1L)).willReturn(Optional.of(Activities.singleDay()));

        // WHEN
        mockMvc.perform(get("/activity/1").contentType(MediaType.APPLICATION_JSON))
            // THEN
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content.number").exists());
    }

    @Test
    @DisplayName("When the activity has a location, then its location is returned")
    void testGetOneActivity_Location() throws Exception {
        final Activity  activity;
        final MvcResult response;
        final JsonNode  json;

        // GIVEN
        activity = Activities.singleDay();
        given(service.getOne(1L)).willReturn(Optional.of(activity));

        // WHEN
        response = mockMvc.perform(get("/activity/1").contentType(MediaType.APPLICATION_JSON))
            .andReturn();

        // THEN
        json = new ObjectMapper().readTree(response.getResponse()
            .getContentAsString());

        Assertions.assertThat(json.path("content")
            .path("location")
            .asText())
            .as("The response contains the activity location")
            .isEqualTo(activity.location());
    }

}
