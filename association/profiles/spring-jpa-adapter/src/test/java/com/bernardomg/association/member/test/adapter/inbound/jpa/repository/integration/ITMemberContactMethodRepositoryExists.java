
package com.bernardomg.association.member.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.member.domain.repository.MemberContactMethodRepository;
import com.bernardomg.association.profile.test.configuration.data.annotation.EmailContactMethod;
import com.bernardomg.association.profile.test.configuration.factory.ContactMethodConstants;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("MemberContactMethodRepository - exists")
class ITMemberContactMethodRepositoryExists {

    @Autowired
    private MemberContactMethodRepository repository;

    @Test
    @DisplayName("When there is an existing contact method, then it exists")
    @EmailContactMethod
    void testExists() {
        final boolean exists;

        // WHEN
        exists = repository.exists(ContactMethodConstants.NUMBER);

        // THEN
        Assertions.assertThat(exists)
            .as("When there is an existing contact method, then it exists")
            .isTrue();
    }

    @Test
    @DisplayName("When there is no contact method, then nothing exists")
    void testExists_NoData() {
        final boolean exists;

        // WHEN
        exists = repository.exists(ContactMethodConstants.NUMBER);

        // THEN
        Assertions.assertThat(exists)
            .as("When there is no contact method, then nothing exists")
            .isFalse();
    }

}
