
package com.bernardomg.association.profile.test.adapter.inbound.jpa.model.unit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bernardomg.association.member.adapter.inbound.jpa.model.MemberContactChannelEntity;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactChannelEntity;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactChannelEntityMapper;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactMethodEntity;
import com.bernardomg.association.profile.domain.exception.MissingContactMethodException;
import com.bernardomg.association.profile.test.configuration.factory.ContactChannels;
import com.bernardomg.association.profile.test.factory.ContactMethodEntities;

@DisplayName("ContactChannelEntityMapper - updateContactChannels")
class TestContactChannelEntityMapperUpdateContactChannels {

    @Test
    @DisplayName("When two equal channels are requested, then both are retained")
    void testUpdateContactChannels_AddsDuplicate() {
        final ContactMethodEntity              method;
        final Collection<ContactChannelEntity> result;

        // GIVEN
        method = ContactMethodEntities.email();

        // WHEN
        result = ContactChannelEntityMapper.updateContactChannels(new ArrayList<>(),
            List.of(ContactChannels.withEmail(), ContactChannels.withEmail()), List.of(method));

        // THEN
        Assertions.assertThat(result)
            .as("Both requested channels are represented")
            .hasSize(2);
    }

    @Test
    @DisplayName("When a member contact channel is requested, then a member contact channel entity is created")
    void testUpdateContactChannels_MemberChannel() {
        final ContactMethodEntity                    method;
        final Collection<MemberContactChannelEntity> result;

        // GIVEN
        method = ContactMethodEntities.email();

        // WHEN
        result = ContactChannelEntityMapper.updateContactChannels(new ArrayList<>(),
            List.of(ContactChannels.withEmail()), List.of(method), MemberContactChannelEntity::new);

        // THEN
        Assertions.assertThat(result)
            .as("The new member channel contains the requested contact information")
            .singleElement()
            .extracting(ContactChannelEntityMapper::toDomain)
            .isEqualTo(ContactChannels.withEmail());
    }

    @Test
    @DisplayName("When a requested contact method is missing, then updating fails")
    void testUpdateContactChannels_MissingMethod() {
        final Collection<ContactChannelEntity> existing;
        final ThrowingCallable                 action;

        // GIVEN
        existing = new ArrayList<>();

        // WHEN
        action = () -> ContactChannelEntityMapper.updateContactChannels(existing, List.of(ContactChannels.withEmail()),
            List.of());

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing contact method is reported")
            .isInstanceOf(MissingContactMethodException.class);
    }

    @Test
    @DisplayName("When a channel is removed, then it is absent from the result")
    void testUpdateContactChannels_Removed() {
        final ContactChannelEntity             channel;
        final ContactMethodEntity              method;
        final Collection<ContactChannelEntity> existing;
        final Collection<ContactChannelEntity> result;

        // GIVEN
        method = ContactMethodEntities.email();
        channel = new ContactChannelEntity();
        channel.setId(1L);
        channel.setContactMethod(method);
        channel.setDetail(ContactChannels.withEmail()
            .detail());
        existing = new ArrayList<>(List.of(channel));

        // WHEN
        result = ContactChannelEntityMapper.updateContactChannels(existing, List.of(), List.of(method));

        // THEN
        Assertions.assertThat(result)
            .as("The omitted contact channel is removed")
            .isEmpty();
    }

    @Test
    @DisplayName("When only one of two equal channels is requested, then one channel is retained")
    void testUpdateContactChannels_RemovesDuplicate() {
        final ContactChannelEntity             first;
        final ContactChannelEntity             second;
        final ContactMethodEntity              method;
        final Collection<ContactChannelEntity> existing;
        final Collection<ContactChannelEntity> result;

        // GIVEN
        method = ContactMethodEntities.email();
        first = new ContactChannelEntity();
        first.setId(1L);
        first.setContactMethod(method);
        first.setDetail(ContactChannels.withEmail()
            .detail());
        second = new ContactChannelEntity();
        second.setId(2L);
        second.setContactMethod(method);
        second.setDetail(ContactChannels.withEmail()
            .detail());
        existing = new ArrayList<>(List.of(first, second));

        // WHEN
        result = ContactChannelEntityMapper.updateContactChannels(existing, List.of(ContactChannels.withEmail()),
            List.of(method));

        // THEN
        Assertions.assertThat(result)
            .as("Only the requested number of matching channels remains")
            .singleElement()
            .isSameAs(first);
    }

    @Test
    @DisplayName("When an unchanged channel is requested, then its entity is retained")
    void testUpdateContactChannels_Unchanged() {
        final ContactChannelEntity             channel;
        final ContactMethodEntity              method;
        final Collection<ContactChannelEntity> existing;
        final Collection<ContactChannelEntity> result;

        // GIVEN
        method = ContactMethodEntities.email();
        channel = new ContactChannelEntity();
        channel.setId(1L);
        channel.setContactMethod(method);
        channel.setDetail(ContactChannels.withEmail()
            .detail());
        existing = new ArrayList<>(List.of(channel));

        // WHEN
        result = ContactChannelEntityMapper.updateContactChannels(existing, List.of(ContactChannels.withEmail()),
            List.of(method));

        // THEN
        Assertions.assertThat(result)
            .as("The original contact channel entity is retained")
            .singleElement()
            .isSameAs(channel);
    }

}
