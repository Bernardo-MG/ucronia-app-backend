
package com.bernardomg.association.member.test.adapter.inbound.jpa.repository.integration;

import java.util.Collection;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.fee.test.configuration.factory.FeeConstants;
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
import com.bernardomg.association.profile.test.configuration.factory.ProfileConstants;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaMemberRepository - saveAll")
class ITMemberRepositorySaveAll {

    @Autowired
    private ProfileSpringRepository profileSpringRepository;

    @Autowired
    private MemberRepository        repository;

    @Autowired
    private MemberSpringRepository  springRepository;

    @Test
    @DisplayName("When no data is received, then nothing is saved")
    void testSaveAll_Empty() {
        final Iterable<MemberEntity> entities;

        // WHEN
        repository.saveAll(List.of());

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When no data is received, then nothing is saved")
            .isEmpty();
    }

    @Test
    @DisplayName("When saving members with an added contact channel, then the channel is persisted")
    @PositiveFeeType
    @ActiveMember
    @EmailContactMethod
    void testSaveAll_Existing_AddContactChannel() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.withEmail();

        // WHEN
        repository.saveAll(List.of(member));

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("The new contact channel is persisted")
            .singleElement()
            .extracting(entity -> entity.getProfile()
                .getContactChannels())
            .asInstanceOf(InstanceOfAssertFactories.collection(ContactChannelEntity.class))
            .singleElement()
            .extracting(ContactChannelEntity::getDetail)
            .isEqualTo(ProfileConstants.EMAIL);
    }

    @Test
    @DisplayName("When changing the member name, then the member is persisted")
    @PositiveFeeType
    @ActiveMember
    void testSaveAll_Existing_NameChange_PersistedData() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.firstNameChange();

        // WHEN
        repository.saveAll(List.of(member));

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When changing the member name, then the member is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "profile.id", "profile.number", "profile.contactChannels.id", "profile.audit")
            .isEqualTo(MemberEntities.firstNameChange());
    }

    @Test
    @DisplayName("When saving members with a removed contact channel, then the channel is deleted")
    @PositiveFeeType
    @ActiveMemberWithEmail
    void testSaveAll_Existing_RemoveContactChannel() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.active();

        // WHEN
        repository.saveAll(List.of(member));

        // THEN
        entities = springRepository.findAll();
        Assertions.assertThat(entities)
            .as("The member no longer has contact channels")
            .singleElement()
            .extracting(entity -> entity.getProfile()
                .getContactChannels())
            .asInstanceOf(InstanceOfAssertFactories.COLLECTION)
            .isEmpty();
    }

    @Test
    @PositiveFeeType
    @DisplayName("When multiple new members are saved, then consecutive member numbers are assigned")
    void testSaveAll_NewMembers_MemberNumbers() {
        final List<Member>       members;
        final Collection<Member> created;

        // GIVEN
        members = List.of(Members.forCreation(2), Members.forCreation(3));

        // WHEN
        created = repository.saveAll(members);

        // THEN
        Assertions.assertThat(created)
            .as("The new members receive consecutive membership numbers")
            .extracting(Member::memberNumber)
            .containsExactly(1L, 2L);
    }

    @Test
    @PositiveFeeType
    @DisplayName("When multiple new members are saved, then consecutive profile numbers are assigned")
    void testSaveAll_NewMembers_ProfileNumbers() {
        final List<Member>       members;
        final Collection<Member> created;

        // GIVEN
        members = List.of(Members.forCreation(2), Members.forCreation(3));

        // WHEN
        created = repository.saveAll(members);

        // THEN
        Assertions.assertThat(created)
            .as("The new profiles receive consecutive numbers")
            .extracting(Member::number)
            .containsExactly(1L, 2L);
    }

    @Test
    @DisplayName("When there is a valid member, then the member is persisted")
    @PositiveFeeType
    void testSaveAll_PersistedData() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.toCreate();

        // WHEN
        repository.saveAll(List.of(member));

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When there is a valid member, then the member is persisted")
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
    void testSaveAll_RemoveType_NoChange() {
        final Member                 member;
        final Iterable<MemberEntity> entities;

        // GIVEN
        member = Members.withoutType();

        // WHEN
        repository.saveAll(List.of(member));

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When the type is removed, then the member is not changed")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "profile.id", "profile.number", "profile.contactChannels.id", "profile.audit")
            .isEqualTo(MemberEntities.active());
    }

    @Test
    @DisplayName("When there is a valid member, then the created member is returned")
    @PositiveFeeType
    void testSaveAll_ReturnedData() {
        final Member             member;
        final Collection<Member> saved;

        // GIVEN
        member = Members.toCreate();

        // WHEN
        saved = repository.saveAll(List.of(member));

        // THEN
        Assertions.assertThat(saved)
            .as("When there is a valid member, then the created member is returned")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Members.created());
    }

    @Test
    @DisplayName("When the member is persisted, then the profile types includes the member type")
    @PositiveFeeType
    void testSaveAll_SetsType() {
        final Member        member;
        final ProfileEntity profile;

        // GIVEN
        member = Members.toCreate();

        // WHEN
        repository.saveAll(List.of(member));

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
    @DisplayName("When two members with the same fee type are saved, then both retain the fee type")
    @PositiveFeeType
    void testSaveAll_SharedFeeType() {
        final Member first;
        final Member second;

        // GIVEN
        first = Members.active();
        second = Members.alternativeActive();

        // WHEN
        repository.saveAll(List.of(first, second));

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("Both persisted members reference the same fee type")
            .extracting(entity -> entity.getFeeType()
                .getNumber())
            .containsExactly(FeeConstants.FEE_TYPE_NUMBER, FeeConstants.FEE_TYPE_NUMBER);
    }

    @Test
    @DisplayName("When saving members with contact channels, then the returned members contain the channels")
    @PositiveFeeType
    @EmailContactMethod
    void testSaveAll_WithContactChannel_ReturnedData() {
        final Member             member;
        final Collection<Member> saved;

        // GIVEN
        member = Members.withEmail();

        // WHEN
        saved = repository.saveAll(List.of(member));

        // THEN
        Assertions.assertThat(saved)
            .as("The saved member contains the requested channels")
            .singleElement()
            .extracting(Member::contactChannels)
            .isEqualTo(member.contactChannels());
    }

}
