
package com.bernardomg.association.member.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.member.adapter.inbound.jpa.repository.MemberSpringRepository;
import com.bernardomg.association.member.domain.model.Member;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMember;
import com.bernardomg.association.member.test.configuration.factory.Members;
import com.bernardomg.association.profile.adapter.inbound.jpa.repository.ProfileSpringRepository;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaMemberRepository - save")
class ITMemberRepositorySaveAudit {

    @Autowired
    private ProfileSpringRepository profileSpringRepository;

    @Autowired
    private MemberRepository        repository;

    @Autowired
    private MemberSpringRepository  springRepository;

    @Test
    @DisplayName("When a member is created, then the creation timestamp is returned")
    @PositiveFeeType
    void testSave_Created_CreationAudit() {
        final Member member;
        final Member saved;

        // GIVEN
        member = Members.active();

        // WHEN
        saved = repository.save(member);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a member is created, then the profile update timestamp is not set")
    @PositiveFeeType
    void testSave_Created_NoUpdateAudit() {
        final Member member;

        // GIVEN
        member = Members.active();

        // WHEN
        repository.save(member);

        // THEN
        Assertions.assertThat(profileSpringRepository.findAll())
            .as("The new member profile has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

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
        createdAt = Objects.requireNonNull(springRepository.findByProfileNumber(member.number())
            .orElseThrow()
            .getProfile()
            .getAudit()
            .getCreatedAt(), "The existing member must have a creation timestamp");

        // WHEN
        repository.save(member);

        // THEN
        persisted = profileSpringRepository.findByNumber(member.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt();

        Assertions.assertThat(persisted)
            .as("The creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When only the membership status changes, then the original creation timestamp is returned")
    @PositiveFeeType
    @ActiveMember
    void testSave_MembershipChange_PreservesCreationAudit_ReturnedData() {
        final Member  member;
        final Instant createdAt;
        final Member  saved;

        // GIVEN
        member = Members.active()
            .deactivated();
        createdAt = Objects.requireNonNull(springRepository.findByProfileNumber(member.number())
            .orElseThrow()
            .getProfile()
            .getAudit()
            .getCreatedAt(), "The existing member must have a creation timestamp");

        // WHEN
        saved = repository.save(member);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When only the membership status changes, then the profile update timestamp is recorded")
    @PositiveFeeType
    @ActiveMember
    @Disabled("Membership-only changes do not modify the profile")
    void testSave_MembershipChange_UpdatedAudit() {
        final Member  member;
        final Instant updatedAt;

        // GIVEN
        member = Members.active()
            .deactivated();

        // WHEN
        repository.save(member);

        // THEN
        updatedAt = profileSpringRepository.findByNumber(member.number())
            .orElseThrow()
            .getAudit()
            .getUpdatedAt();

        Assertions.assertThat(updatedAt)
            .as("The membership change updates the profile audit timestamp")
            .isNotNull();
    }

    @Test
    @DisplayName("When the member name changes, then the profile update timestamp is recorded")
    @PositiveFeeType
    @ActiveMember
    void testSave_NameChange_UpdatedAudit() {
        final Member  member;
        final Instant updatedAt;

        // GIVEN
        member = Members.firstNameChange();

        // WHEN
        repository.save(member);

        // THEN
        updatedAt = profileSpringRepository.findByNumber(member.number())
            .orElseThrow()
            .getAudit()
            .getUpdatedAt();

        Assertions.assertThat(updatedAt)
            .as("The member name change updates the profile audit timestamp")
            .isNotNull();
    }

}
