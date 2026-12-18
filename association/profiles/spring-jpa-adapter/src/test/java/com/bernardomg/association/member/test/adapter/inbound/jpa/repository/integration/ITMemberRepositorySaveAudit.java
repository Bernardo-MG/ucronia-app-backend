
package com.bernardomg.association.member.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.member.adapter.inbound.jpa.repository.MemberSpringRepository;
import com.bernardomg.association.member.domain.model.Member;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMember;
import com.bernardomg.association.member.test.configuration.factory.Members;
import com.bernardomg.association.profile.test.configuration.repository.ProfileVerificationRepository;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = { TestApplication.class, ITMemberRepositorySaveAudit.AuditConfiguration.class })
@DisplayName("JpaMemberRepository - save")
class ITMemberRepositorySaveAudit {

    @TestConfiguration
    @EnableJpaAuditing
    static class AuditConfiguration {}

    @Autowired
    private MemberRepository              repository;

    @Autowired
    private MemberSpringRepository        springRepository;

    @Autowired
    private ProfileVerificationRepository verificationRepository;

    @Test
    @DisplayName("When only the membership status changes, then the original creation timestamp is retained")
    @PositiveFeeType
    @ActiveMember
    void testSave_MembershipChange_CreationAudit() {
        final Member  member;
        final Instant createdAt;
        final Instant persisted;

        // GIVEN
        member = Members.active()
            .deactivated();
        createdAt = verificationRepository.findCreatedAt(member.number());

        // WHEN
        repository.save(member);

        // THEN
        springRepository.flush();
        persisted = verificationRepository.findCreatedAt(member.number());

        Assertions.assertThat(persisted)
            .as("The creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When only the membership status changes, then the profile update timestamp is recorded")
    @PositiveFeeType
    @ActiveMember
    void testSave_MembershipChange_UpdatedAudit() {
        final Member  member;
        final Instant updatedAt;

        // GIVEN
        member = Members.active()
            .deactivated();

        // WHEN
        repository.save(member);

        // THEN
        springRepository.flush();
        updatedAt = verificationRepository.findUpdatedAt(member.number());

        Assertions.assertThat(updatedAt)
            .as("The membership change updates the profile audit timestamp")
            .isNotNull();
    }

}
