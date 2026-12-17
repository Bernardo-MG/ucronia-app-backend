/**
 * The MIT License (MIT)
 * <p>
 * Copyright (c) 2022-2025 Bernardo Martínez Garrido
 * <p>
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * <p>
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * <p>
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.bernardomg.association.profile.adapter.inbound.jpa.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.bernardomg.association.profile.domain.model.ContactChannel;
import com.bernardomg.association.profile.domain.model.Name;
import com.bernardomg.association.profile.domain.model.Profile;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

/**
 * Profile entity mapper.
 */
public final class ProfileEntityMapper {

    public static final Profile toDomain(final ProfileEntity entity) {
        final Name                       name;
        final Collection<ContactChannel> contactChannels;
        final AuditDetails               audit;

        name = new Name(entity.getFirstName(), entity.getLastName(), Optional.ofNullable(entity.getNickname()));

        contactChannels = entity.getContactChannels()
            .stream()
            .map(ContactChannelEntityMapper::toDomain)
            .toList();

        audit = toDomain(entity.getAudit());
        return new Profile(Optional.ofNullable(entity.getIdentifier()), entity.getNumber(), name,
            Optional.ofNullable(entity.getBirthDate()), contactChannels, Optional.ofNullable(entity.getAddress()),
            Optional.ofNullable(entity.getComments()), entity.getTypes(), audit);
    }

    public static final ProfileEntity toEntity(final Profile data,
            final Collection<ContactMethodEntity> contactMethods) {
        final ProfileEntity entity;

        entity = new ProfileEntity();
        entity.setNumber(data.number());
        entity.setTypes(new HashSet<>(data.types()));

        return toEntity(entity, data, contactMethods);
    }

    public static final ProfileEntity toEntity(final ProfileEntity entity, final Profile data,
            final Collection<ContactMethodEntity> contactMethods) {
        final Collection<ContactChannelEntity> contactChannels;

        entity.setFirstName(data.name()
            .firstName());
        entity.setLastName(data.name()
            .lastName());
        entity.setNickname(data.name()
            .nickname()
            .orElse(null));
        entity.setIdentifier(data.identifier()
            .orElse(null));
        entity.setBirthDate(data.birthDate()
            .orElse(null));
        entity.setAddress(data.address()
            .orElse(null));
        entity.setComments(data.comments()
            .orElse(null));

        contactChannels = data.contactChannels()
            .stream()
            .map(c -> toEntity(c, contactMethods))
            .collect(Collectors.toCollection(ArrayList::new));
        if (entity.getContactChannels() != null) {
            // Keep unchanged contact channels, including their database identities.
            entity.getContactChannels()
                .removeIf(existing -> {
                    final Iterator<ContactChannelEntity> iterator = contactChannels.iterator();
                    while (iterator.hasNext()) {
                        final ContactChannelEntity channel = iterator.next();
                        if (Objects.equals(existing.getContactMethod()
                            .getNumber(), channel.getContactMethod()
                                .getNumber())
                                && Objects.equals(existing.getDetail(), channel.getDetail())) {
                            iterator.remove();
                            return false;
                        }
                    }
                    return true;
                });
            entity.getContactChannels()
                .addAll(contactChannels);
        } else {
            entity.setContactChannels(contactChannels);
        }

        return entity;
    }

    private static final AuditUser toAuditDomain(final AuditUserEntity user) {
        final AuditUser auditUser;

        if (user == null) {
            auditUser = null;
        } else {
            auditUser = new AuditUser(user.getEmail(), user.getUsername(), user.getName());
        }

        return auditUser;
    }

    private static final AuditDetails toDomain(final AuditMetadata audit) {
        final AuditDetails auditDetails;

        if (audit == null) {
            auditDetails = new AuditDetails();
        } else {
            auditDetails = new AuditDetails(audit.getCreatedAt(), toAuditDomain(audit.getCreatedBy()),
                audit.getUpdatedAt(), toAuditDomain(audit.getUpdatedBy()));
        }

        return auditDetails;
    }

    private static final ContactChannelEntity toEntity(final ContactChannel data,
            final Collection<ContactMethodEntity> contactMethods) {
        final ContactChannelEntity          entity;
        final Optional<ContactMethodEntity> contactMethod;

        contactMethod = contactMethods.stream()
            .filter(m -> m.getNumber()
                .equals(data.contactMethod()
                    .number()))
            .findFirst();

        entity = new ContactChannelEntity();
        entity.setContactMethod(contactMethod.get());
        entity.setDetail(data.detail());

        return entity;
    }

    private ProfileEntityMapper() {
        super();
    }

}
