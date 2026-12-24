
package com.bernardomg.association.member.test.configuration.factory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import com.bernardomg.association.fee.adapter.inbound.jpa.model.FeeTypeEntity;
import com.bernardomg.association.fee.test.configuration.factory.FeeConstants;
import com.bernardomg.association.member.adapter.inbound.jpa.model.MemberEntityConstants;
import com.bernardomg.association.member.adapter.inbound.jpa.model.ReadMemberEntity;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactChannelEntity;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ProfileEntity;
import com.bernardomg.association.profile.test.configuration.factory.ProfileConstants;
import com.bernardomg.association.profile.test.factory.ContactMethodEntities;

public final class ReadMemberEntities {

    public static final ReadMemberEntity active() {
        final ReadMemberEntity entity;
        final FeeTypeEntity    feeType;
        final ProfileEntity    profile;

        feeType = new FeeTypeEntity();
        feeType.setId(1L);
        feeType.setNumber(FeeConstants.FEE_TYPE_NUMBER);
        feeType.setName(FeeConstants.FEE_TYPE_NAME);
        feeType.setAmount(FeeConstants.FEE_TYPE_AMOUNT);

        profile = new ProfileEntity();

        entity = new ReadMemberEntity();
        entity.setProfile(profile);
        entity.setId(1L);
        profile.setId(1L);
        profile.setNumber(MemberConstants.NUMBER);
        entity.setMemberNumber(MemberConstants.MEMBER_NUMBER);
        profile.setFirstName(ProfileConstants.FIRST_NAME);
        profile.setLastName(ProfileConstants.LAST_NAME);
        profile.setBirthDate(MemberConstants.BIRTH_DATE);
        profile.setIdentifier(MemberConstants.IDENTIFIER);
        profile.setContactChannels(new ArrayList<>(List.of()));
        profile.setAddress(MemberConstants.ADDRESS);
        profile.setComments(MemberConstants.COMMENTS);
        entity.setFeeType(feeType);
        entity.setActive(true);
        entity.setRenew(true);
        profile.setTypes(new HashSet<>(List.of(MemberEntityConstants.PROFILE_TYPE)));

        return entity;
    }

    public static final ReadMemberEntity alternative() {
        final ReadMemberEntity entity;
        final FeeTypeEntity    feeType;
        final ProfileEntity    profile;

        feeType = new FeeTypeEntity();
        feeType.setId(1L);
        feeType.setNumber(FeeConstants.FEE_TYPE_NUMBER);
        feeType.setName(FeeConstants.FEE_TYPE_NAME);
        feeType.setAmount(FeeConstants.FEE_TYPE_AMOUNT);

        profile = new ProfileEntity();

        entity = new ReadMemberEntity();
        entity.setProfile(profile);
        entity.setId(2L);
        profile.setId(2L);
        profile.setNumber(MemberConstants.ALTERNATIVE_NUMBER);
        entity.setMemberNumber(MemberConstants.ALTERNATIVE_MEMBER_NUMBER);
        profile.setFirstName(ProfileConstants.FIRST_NAME);
        profile.setLastName(ProfileConstants.LAST_NAME);
        profile.setBirthDate(MemberConstants.BIRTH_DATE);
        profile.setIdentifier("6789");
        profile.setContactChannels(new ArrayList<>());
        profile.setAddress(MemberConstants.ADDRESS);
        profile.setComments(MemberConstants.COMMENTS);
        entity.setFeeType(feeType);
        entity.setActive(true);
        entity.setRenew(true);
        profile.setTypes(new HashSet<>(List.of(MemberEntityConstants.PROFILE_TYPE)));

        return entity;
    }

    public static final ReadMemberEntity created() {
        final ReadMemberEntity entity;
        final FeeTypeEntity    feeType;
        final ProfileEntity    profile;

        feeType = new FeeTypeEntity();
        feeType.setId(1L);
        feeType.setNumber(FeeConstants.FEE_TYPE_NUMBER);
        feeType.setName(FeeConstants.FEE_TYPE_NAME);
        feeType.setAmount(FeeConstants.FEE_TYPE_AMOUNT);

        profile = new ProfileEntity();

        entity = new ReadMemberEntity();
        entity.setProfile(profile);
        entity.setId(1L);
        profile.setId(1L);
        profile.setNumber(MemberConstants.NUMBER);
        entity.setMemberNumber(MemberConstants.MEMBER_NUMBER);
        profile.setFirstName(ProfileConstants.FIRST_NAME);
        profile.setLastName(ProfileConstants.LAST_NAME);
        profile.setBirthDate(MemberConstants.BIRTH_DATE);
        profile.setIdentifier(MemberConstants.IDENTIFIER);
        profile.setContactChannels(new ArrayList<>(List.of()));
        profile.setAddress(MemberConstants.ADDRESS);
        profile.setComments(MemberConstants.COMMENTS);
        entity.setFeeType(feeType);
        entity.setActive(true);
        entity.setRenew(true);
        profile.setTypes(new HashSet<>(List.of(MemberEntityConstants.PROFILE_TYPE)));

        return entity;
    }

    public static final ReadMemberEntity firstNameChange() {
        final ReadMemberEntity entity;
        final FeeTypeEntity    feeType;
        final ProfileEntity    profile;

        feeType = new FeeTypeEntity();
        feeType.setId(1L);
        feeType.setNumber(FeeConstants.FEE_TYPE_NUMBER);
        feeType.setName(FeeConstants.FEE_TYPE_NAME);
        feeType.setAmount(FeeConstants.FEE_TYPE_AMOUNT);

        profile = new ProfileEntity();

        entity = new ReadMemberEntity();
        entity.setProfile(profile);
        entity.setId(1L);
        profile.setId(1L);
        profile.setNumber(MemberConstants.NUMBER);
        entity.setMemberNumber(MemberConstants.MEMBER_NUMBER);
        profile.setFirstName(MemberConstants.CHANGED_FIRST_NAME);
        profile.setLastName(ProfileConstants.LAST_NAME);
        profile.setBirthDate(MemberConstants.BIRTH_DATE);
        profile.setIdentifier("6789");
        profile.setContactChannels(new ArrayList<>());
        profile.setAddress(MemberConstants.ADDRESS);
        profile.setComments(MemberConstants.COMMENTS);
        entity.setFeeType(feeType);
        entity.setActive(true);
        entity.setRenew(true);
        profile.setTypes(new HashSet<>(List.of(MemberEntityConstants.PROFILE_TYPE)));

        return entity;
    }

    public static final ReadMemberEntity withEmail() {
        final ReadMemberEntity     entity;
        final FeeTypeEntity        feeType;
        final ContactChannelEntity contactChannelEntity;
        final ProfileEntity        profile;

        contactChannelEntity = new ContactChannelEntity();
        contactChannelEntity.setContactMethod(ContactMethodEntities.email());
        contactChannelEntity.setDetail(ProfileConstants.EMAIL);

        feeType = new FeeTypeEntity();
        feeType.setId(1L);
        feeType.setNumber(FeeConstants.FEE_TYPE_NUMBER);
        feeType.setName(FeeConstants.FEE_TYPE_NAME);
        feeType.setAmount(FeeConstants.FEE_TYPE_AMOUNT);

        profile = new ProfileEntity();

        entity = new ReadMemberEntity();
        entity.setProfile(profile);
        entity.setId(1L);
        profile.setId(1L);
        profile.setNumber(MemberConstants.NUMBER);
        entity.setMemberNumber(MemberConstants.MEMBER_NUMBER);
        profile.setFirstName(ProfileConstants.FIRST_NAME);
        profile.setLastName(ProfileConstants.LAST_NAME);
        profile.setBirthDate(MemberConstants.BIRTH_DATE);
        profile.setIdentifier("6789");
        profile.setContactChannels(new ArrayList<>(List.of(contactChannelEntity)));
        profile.setAddress(MemberConstants.ADDRESS);
        profile.setComments(MemberConstants.COMMENTS);

        entity.setFeeType(feeType);
        entity.setActive(true);
        entity.setRenew(true);

        profile.setTypes(new HashSet<>(List.of(MemberEntityConstants.PROFILE_TYPE)));

        return entity;
    }

    private ReadMemberEntities() {
        super();
    }

}
