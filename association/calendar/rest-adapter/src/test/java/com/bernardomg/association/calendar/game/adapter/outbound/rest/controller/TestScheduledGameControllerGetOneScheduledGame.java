
package com.bernardomg.association.calendar.game.adapter.outbound.rest.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.bernardomg.association.calendar.domain.model.CalendarStatus;
import com.bernardomg.association.calendar.game.domain.model.ScheduledGame;
import com.bernardomg.association.calendar.game.test.configuration.factory.ScheduledGames;
import com.bernardomg.association.calendar.game.usecase.service.ScheduledGameService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("ScheduledGameController - getOneScheduledGame")
class TestScheduledGameControllerGetOneScheduledGame {

    @InjectMocks
    private ScheduledGameController controller;

    private MockMvc                 mockMvc;

    @Mock
    private ScheduledGameService    service;

    @BeforeEach
    void setUp() {
        final LocalValidatorFactoryBean validator;

        validator = new LocalValidatorFactoryBean();
        validator.setMessageInterpolator(new ParameterMessageInterpolator());
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .setValidator(validator)
            .build();
    }

    @Test
    @DisplayName("When the scheduled game exists, then it is returned")
    void testGetOneScheduledGame() throws Exception {
        // GIVEN
        given(service.getOne(1L)).willReturn(Optional.of(ScheduledGames.zeroRecurrence()));

        // WHEN
        mockMvc.perform(get("/game/1").contentType(MediaType.APPLICATION_JSON))
            // THEN
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("When the scheduled game is pending review, then its status is returned")
    void testGetOneScheduledGame_PendingReview() throws Exception {
        final ScheduledGame scheduledGame;
        final MvcResult     response;
        final JsonNode      json;

        // GIVEN
        scheduledGame = ScheduledGames.forStatus(CalendarStatus.PENDING_REVIEW);
        given(service.getOne(1L)).willReturn(Optional.of(scheduledGame));

        // WHEN
        response = mockMvc.perform(get("/game/1").contentType(MediaType.APPLICATION_JSON))
            .andReturn();

        // THEN
        json = new ObjectMapper().readTree(response.getResponse()
            .getContentAsString());

        Assertions.assertThat(json.path("content")
            .path("status")
            .asText())
            .as("The pending-review status is serialized using its correct API value")
            .isEqualTo("pending_review");
    }

}
