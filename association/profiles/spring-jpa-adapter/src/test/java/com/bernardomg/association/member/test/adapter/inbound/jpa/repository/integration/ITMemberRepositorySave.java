
package com.bernardomg.association.member.test.adapter.inbound.jpa.repository.integration;

import java.util.Collection;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.SoftAssertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.domain.exception.MissingFeeTypeException;
import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.member.adapter.inbound.jpa.model.MemberEntity;
import com.bernardomg.association.member.adapter.inbound.jpa.model.MemberEntityConstants;
import com.bernardomg.association.member.adapter.inbound.jpa.repository.MemberSpringRepository;
import com.bernardomg.association.member.domain.model.Member;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMember;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMemberWithEmail;
import com.bernardomg.association.member.test.configuration.factory.MemberEntities;
import com.bernardomg.association.member.test.configuration.factory.Members;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactChannelEntity;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ProfileEntity;
import com.bernardomg.association.profile.adapter.inbound.jpa.repository.ProfileSpringRepository;
import com.bernardomg.association.profile.test.configuration.data.annotation.EmailContactMethod;
import com.bernardomg.association.profile.test.configuration.data.annotation.ProfileWithEmail;
import com.bernardomg.association.profile.test.configuration.data.annotation.ValidProfile;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaMemberRepository - save")
class ITMemberRepositorySave {

    @Autowired
    private ProfileSpringRepository profileSpringRepository;

    @Autowired
    private MemberRepository        repository;

    @Autowired
    private MemberSpringRepository  springRepository;

    @Test
    @PositiveFeeType
    @ValidProfile
    @DisplayName("When a member is saved, then its profile number is unchanged and its member number is generated")
    void testSave_AssignsMemberNumberWithoutChangingProfileNumber() {
        final Member member;
        final Member saved;

        // GIVEN
        member = Members.toCreate();

        // WHEN
        saved = repository.save(member);

        // THEN
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(saved.number())
                .as("The existing profile number is retained")
                .isEqualTo(member.number());
            softly.assertThat(saved.memberNumber())
                .as("The generated member number is positive")
                .isPositive();
            softly.assertThat(repository.findOne(saved.number())
                .orElseThrow()
                .memberNumber())
                .as("The generated member number is persisted")
                .isEqualTo(saved.memberNumber());
        });
    }

    @Test
    @DisplayName("When a member exists and a contact method is added, then the member is persisted")
    @PositiveFeeType
    @EmailContactMethod
    @ActiveMember
    void testSave_Existing_AddContactMethod_PersistedData() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.withEmail();

        // WHEN
        repository.save(member);

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When a member exists and a contact method is added, then the member is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "memberNumber", "profile.id", "profile.number", "profile.contactChannels.id",
                "profile.audit")
            .isEqualTo(MemberEntities.withEmail());
    }

    @Test
    @DisplayName("When a member name is changed, then the member is persisted")
    @PositiveFeeType
    @ActiveMember
    void testSave_Existing_NameChange_PersistedData() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.firstNameChange();

        // WHEN
        repository.save(member);

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When a member name is changed, then the member is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "memberNumber", "profile.id", "profile.number", "profile.contactChannels.id",
                "profile.audit")
            .isEqualTo(MemberEntities.firstNameChange());
    }

    @Test
    @DisplayName("When a contact channel is removed from an existing member, then the channel is deleted")
    @PositiveFeeType
    @ActiveMemberWithEmail
    void testSave_Existing_RemoveContactMethod_PersistedData() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.active();

        // WHEN
        repository.save(member);

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When a contact channel is removed from an existing member, then the channel is deleted")
            .singleElement()
            .extracting(entity -> entity.getProfile()
                .getContactChannels())
            .asInstanceOf(InstanceOfAssertFactories.COLLECTION)
            .isEmpty();
    }

    @Test
    @DisplayName("When deactivating a member, then an unchanged contact channel keeps its identity")
    @PositiveFeeType
    @ActiveMemberWithEmail
    void testSave_Existing_RetainsContactChannel() {
        final Member                           member;
        final Long                             channelId;
        final Collection<ContactChannelEntity> channels;

        // GIVEN
        member = Members.withEmail()
            .deactivated();
        channelId = profileSpringRepository.findByNumber(member.number())
            .orElseThrow()
            .getContactChannels()
            .iterator()
            .next()
            .getId();

        // WHEN
        repository.save(member);

        // THEN
        channels = springRepository.findByProfileNumber(member.number())
            .orElseThrow()
            .getProfile()
            .getContactChannels();

        Assertions.assertThat(channels)
            .as("When deactivating a member, then an unchanged contact channel keeps its identity")
            .singleElement()
            .extracting(ContactChannelEntity::getId)
            .isEqualTo(channelId);
    }

    @Test
    @DisplayName("When a member exists, then the created member is returned")
    @PositiveFeeType
    @ActiveMember
    void testSave_Existing_ReturnedData() {
        final Member member;
        final Member saved;

        // GIVEN
        member = Members.active();

        // WHEN
        saved = repository.save(member);

        // THEN
        Assertions.assertThat(saved)
            .as("When a member exists, then the created member is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "memberNumber")
            .isEqualTo(Members.active());
    }

    @Test
    @DisplayName("When a member doesn't exist but the profile does, then the member is persisted")
    @PositiveFeeType
    @ValidProfile
    void testSave_ExistingProfile_PersistedData() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.active();

        // WHEN
        repository.save(member);

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When a member doesn't exist but the profile does, then the member is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "memberNumber", "profile.id", "profile.number", "profile.contactChannels.id",
                "profile.audit")
            .isEqualTo(MemberEntities.active());
    }

    @Test
    @DisplayName("When a profile with an email becomes a member, then its contact channel identity is retained")
    @PositiveFeeType
    @EmailContactMethod
    @ProfileWithEmail
    void testSave_ExistingProfile_RetainsContactChannel() {
        final Member member;
        final Long   channelId;

        // GIVEN
        member = Members.withEmail();
        channelId = profileSpringRepository.findByNumber(member.number())
            .orElseThrow()
            .getContactChannels()
            .iterator()
            .next()
            .getId();

        // WHEN
        repository.save(member);

        // THEN
        Assertions.assertThat(springRepository.findByProfileNumber(member.number())
            .orElseThrow()
            .getProfile()
            .getContactChannels())
            .as("The new membership uses the existing profile contact channel")
            .singleElement()
            .extracting(ContactChannelEntity::getId)
            .isEqualTo(channelId);
    }

    @Test
    @DisplayName("When an existing profile becomes a member, then the original profile is reused")
    @PositiveFeeType
    @ValidProfile
    void testSave_ExistingProfile_ReusesIdentity() {
        final Member member;
        final Long   profileId;

        // GIVEN
        member = Members.toCreate();
        profileId = profileSpringRepository.findByNumber(member.number())
            .orElseThrow()
            .getId();

        // WHEN
        repository.save(member);

        // THEN
        Assertions.assertThat(profileSpringRepository.findAll())
            .as("Only the original profile is persisted")
            .singleElement()
            .extracting(ProfileEntity::getId)
            .isEqualTo(profileId);
    }

    @Test
    @PositiveFeeType
    @ActiveMember
    @DisplayName("When an existing member is updated, then its member number is retained")
    void testSave_KeepsMemberNumberWhenUpdating() {
        final Member existing;
        final Member member;
        final Member saved;

        // GIVEN
        existing = repository.findOne(Members.active()
            .number())
            .orElseThrow();
        member = Members.firstNameChange();

        // WHEN
        saved = repository.save(member);

        // THEN
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(saved.memberNumber())
                .as("When an existing member is updated, then its member number is retained")
                .isEqualTo(existing.memberNumber());
            softly.assertThat(saved.activated()
                .memberNumber())
                .as("When an existing member is updated, then its member number is retained")
                .isEqualTo(existing.memberNumber());
            softly.assertThat(saved.deactivated()
                .memberNumber())
                .as("When an existing member is updated, then its member number is retained")
                .isEqualTo(existing.memberNumber());
        });
    }

    @Test
    @DisplayName("When the fee type does not exist, then saving fails")
    void testSave_MissingFeeType() {
        final Member           member;
        final ThrowingCallable action;

        // GIVEN
        member = Members.active();

        // WHEN
        action = () -> repository.save(member);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing fee type is reported")
            .isInstanceOf(MissingFeeTypeException.class);
    }

    @Test
    @DisplayName("When there is a member, then the member is persisted")
    @PositiveFeeType
    void testSave_PersistedData() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.active();

        // WHEN
        repository.save(member);

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When there is a member, then the member is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "memberNumber", "profile.id", "profile.number", "profile.contactChannels.id",
                "profile.audit")
            .isEqualTo(MemberEntities.active());
    }

    @Test
    @DisplayName("When the type is removed, then the member is not changed")
    @PositiveFeeType
    @ActiveMember
    void testSave_RemoveType_NoChange() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.withoutType();

        // WHEN
        repository.save(member);

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When the type is removed, then the member is not changed")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "memberNumber", "profile.id", "profile.number", "profile.contactChannels.id",
                "profile.audit")
            .isEqualTo(MemberEntities.active());
    }

    @Test
    @DisplayName("When there is a member, then the created member is returned")
    @PositiveFeeType
    void testSave_ReturnedData() {
        final Member member;
        final Member saved;

        // GIVEN
        member = Members.active();

        // WHEN
        saved = repository.save(member);

        // THEN
        Assertions.assertThat(saved)
            .as("When there is a member, then the created member is returned")
            .usingRecursiveComparison()
            .ignoringFields("memberNumber", "audit")
            .isEqualTo(Members.created());
    }

    @Test
    @DisplayName("When the member is persisted, then the profile types includes the member type")
    @PositiveFeeType
    void testSave_SetsType() {
        final Member        member;
        final ProfileEntity profile;

        // GIVEN
        member = Members.active();

        // WHEN
        repository.save(member);

        // THEN
        profile = profileSpringRepository.findByNumber(1L)
            .get();

        Assertions.assertThat(profile)
            .as("When the member is persisted, then the profile types includes the member type")
            .extracting(ProfileEntity::getTypes)
            .asInstanceOf(InstanceOfAssertFactories.SET)
            .containsExactly(MemberEntityConstants.PROFILE_TYPE);
    }

    @Test
    @DisplayName("When there is a member with contact method, then the member is persisted")
    @PositiveFeeType
    @EmailContactMethod
    void testSave_WithContactMethod_PersistedData() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.withEmail();

        // WHEN
        repository.save(member);

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When there is a member with contact method, then the member is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "memberNumber", "profile.id", "profile.number", "profile.contactChannels.id",
                "profile.audit")
            .isEqualTo(MemberEntities.withEmail());
    }

}
