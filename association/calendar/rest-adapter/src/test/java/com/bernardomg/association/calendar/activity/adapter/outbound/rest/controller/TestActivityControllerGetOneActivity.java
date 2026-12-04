
package com.bernardomg.association.calendar.activity.adapter.outbound.rest.controller;

import static com.bernardomg.testing.mvc.MockMvcBuilder.standalone;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.bernardomg.association.calendar.activity.test.configuration.factory.Activities;
import com.bernardomg.association.calendar.activity.usecase.service.ActivityService;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;

@ExtendWith(MockitoExtension.class)
@DisplayName("ActivityController - getOneActivity")
class TestActivityControllerGetOneActivity {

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
    @DisplayName("When the activity exists, then it is returned")
    void testGetOneActivity() throws Exception {
        // GIVEN
        given(visibilityAuthorizer.getReadAccess()).willReturn(Optional.of(CalendarVisibility.PUBLIC));
        given(service.getOne(1L, Optional.of(CalendarVisibility.PUBLIC)))
            .willReturn(Optional.of(Activities.singleDay()));

        // WHEN
        mockMvc.perform(get("/activity/1").contentType(MediaType.APPLICATION_JSON))
            // THEN
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content.number").exists());
    }

}
