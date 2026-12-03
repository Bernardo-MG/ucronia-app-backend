
package com.bernardomg.association.transaction.adapter.outbound.rest.controller.test;

import static org.hamcrest.Matchers.equalTo;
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

import com.bernardomg.association.transaction.adapter.outbound.rest.controller.TransactionTypeController;
import com.bernardomg.association.transaction.domain.model.TransactionType;
import com.bernardomg.association.transaction.test.configuration.factory.TransactionTypeConstants;
import com.bernardomg.association.transaction.test.configuration.factory.TransactionTypes;
import com.bernardomg.association.transaction.usecase.service.TransactionTypeService;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionTypeController - getOneTransactionType")
class TestTransactionTypeControllerGetOneTransactionType {

    @InjectMocks
    private TransactionTypeController controller;

    private MockMvc                   mockMvc;

    @Mock
    private TransactionTypeService    service;

    @BeforeEach
    void setUp() {
        final LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();

        validator.setMessageInterpolator(new ParameterMessageInterpolator());
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .setValidator(validator)
            .build();
    }

    @Test
    @DisplayName("When the type has audit data, then it is returned")
    void testGetOne_Audit() throws Exception {
        final AuditDetails    audit;
        final TransactionType type;

        // GIVEN
        audit = new AuditDetails(Instant.parse("2025-01-01T10:00:00Z"),
            new AuditUser("creator@example.com", "creator", "Creator"), Instant.parse("2025-01-02T10:00:00Z"),
            new AuditUser("editor@example.com", "editor", "Editor"));
        type = new TransactionType(1L, "Type", "#123456", audit);
        given(service.getOne(1L)).willReturn(Optional.of(type));

        // WHEN
        mockMvc.perform(get("/transaction/type/{number}", 1L).contentType(MediaType.APPLICATION_JSON))
            // THEN
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.audit.createdAt").exists())
            .andExpect(jsonPath("$.content.audit.createdBy.username").value("creator"))
            .andExpect(jsonPath("$.content.audit.updatedAt").exists())
            .andExpect(jsonPath("$.content.audit.updatedBy.username").value("editor"));
    }

    @Test
    @DisplayName("When the transaction exists, then it is returned")
    void testGetOneTransaction() throws Exception {
        // GIVEN
        given(service.getOne(TransactionTypeConstants.NUMBER)).willReturn(Optional.of(TransactionTypes.valid()));

        // WHEN
        mockMvc
            .perform(get("/transaction/type/{number}", TransactionTypeConstants.NUMBER)
                .contentType(MediaType.APPLICATION_JSON))
            // THEN
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content.number").exists())
            .andExpect(jsonPath("$.content.description", equalTo(TransactionTypeConstants.DESCRIPTION)))
            .andExpect(jsonPath("$.content.color", equalTo(TransactionTypeConstants.COLOR)));
    }

}
