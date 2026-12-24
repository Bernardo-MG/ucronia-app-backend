
package com.bernardomg.association.key.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.key.adapter.inbound.jpa.repository.KeyAssignmentSpringRepository;
import com.bernardomg.association.key.domain.repository.KeyAssignmentRepository;
import com.bernardomg.association.key.test.configuration.factory.KeyAssignmentEntities;
import com.bernardomg.association.key.test.configuration.factory.KeyConstants;
import com.bernardomg.association.member.domain.model.Member;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMemberWithKey;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMemberWithKeys;
import com.bernardomg.association.member.test.configuration.factory.MemberConstants;
import com.bernardomg.association.member.test.configuration.factory.Members;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaKeyAssignmentRepository - delete")
class ITKeyAssignmentRepositoryDelete {

    @Autowired
    private MemberRepository              memberRepository;

    @Autowired
    private KeyAssignmentRepository       repository;

    @Autowired
    private KeyAssignmentSpringRepository springRepository;

    @Test
    @DisplayName("When deleting an assignment, then it is deleted")
    @PositiveFeeType
    @ActiveMemberWithKey
    void testDelete() {

        // WHEN
        repository.delete(KeyConstants.NUMBER);

        // THEN
        Assertions.assertThat(springRepository.count())
            .as("When deleting an assignment, then it is deleted")
            .isZero();
    }

    @Test
    @DisplayName("When an assignment is removed, then the member is retained")
    @PositiveFeeType
    @ActiveMemberWithKey
    void testDelete_Member() {
        final Member member;

        // WHEN
        repository.delete(KeyConstants.NUMBER);

        // THEN
        member = memberRepository.findOne(MemberConstants.NUMBER)
            .orElseThrow();
        Assertions.assertThat(member)
            .as("When an assignment is removed, then the member is retained")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Members.active());
    }

    @Test
    @DisplayName("When there is no data, then nothing is deleted")
    void testDelete_NoData() {
        // WHEN
        repository.delete(KeyConstants.NUMBER);

        // THEN
        Assertions.assertThat(springRepository.count())
            .as("When there is no data, then nothing is deleted")
            .isZero();
    }

    @Test
    @DisplayName("When one assignment is removed, then the profile's other assignment is retained")
    @PositiveFeeType
    @ActiveMemberWithKeys
    void testDelete_ProfileWithMultipleKeys() {

        // WHEN
        repository.delete(KeyConstants.NUMBER);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When one assignment is removed, then the profile's other assignment is retained")
            .contains(KeyAssignmentEntities.assignedAlternative());
    }

}
