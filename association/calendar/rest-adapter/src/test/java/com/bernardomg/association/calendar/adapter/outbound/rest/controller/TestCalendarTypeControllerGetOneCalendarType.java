
package com.bernardomg.association.calendar.adapter.outbound.rest.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Optional;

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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.bernardomg.association.calendar.domain.model.CalendarType;
import com.bernardomg.association.calendar.test.configuration.factory.CalendarTypes;
import com.bernardomg.association.calendar.usecase.service.CalendarTypeService;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

@ExtendWith(MockitoExtension.class)
@DisplayName("CalendarTypeController - getOneCalendarType")
class TestCalendarTypeControllerGetOneCalendarType {

    @InjectMocks
    private CalendarTypeController controller;

    private MockMvc                mockMvc;

    @Mock
    private CalendarTypeService    service;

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
    @DisplayName("When the type has audit data, then it is returned")
    void testGetOne_Audit() throws Exception {
        final AuditDetails audit;
        final CalendarType type;

        // GIVEN
        audit = new AuditDetails(Instant.parse("2025-01-01T10:00:00Z"),
            new AuditUser("creator@example.com", "creator", "Creator"), Instant.parse("2025-01-02T10:00:00Z"),
            new AuditUser("editor@example.com", "editor", "Editor"));
        type = new CalendarType(1L, "Type", "#123456", audit);
        given(service.getOne(1L)).willReturn(Optional.of(type));

        // WHEN
        mockMvc.perform(get("/calendar-type/{number}", 1L).contentType(MediaType.APPLICATION_JSON))
            // THEN
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.audit.createdAt").exists())
            .andExpect(jsonPath("$.content.audit.createdBy.username").value("creator"))
            .andExpect(jsonPath("$.content.audit.updatedAt").exists())
            .andExpect(jsonPath("$.content.audit.updatedBy.username").value("editor"));
    }

    @Test
    @DisplayName("When the calendar type exists, then it is returned")
    void testGetOneCalendarType() throws Exception {
        // GIVEN
        given(service.getOne(1L)).willReturn(Optional.of(CalendarTypes.custom()));

        // WHEN
        mockMvc.perform(get("/calendar-type/1").contentType(MediaType.APPLICATION_JSON))
            // THEN
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

}
