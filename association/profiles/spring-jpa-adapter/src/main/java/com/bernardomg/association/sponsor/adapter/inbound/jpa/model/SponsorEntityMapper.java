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

package com.bernardomg.association.sponsor.adapter.inbound.jpa.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;

import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactChannelEntityMapper;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactMethodEntity;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ProfileEntity;
import com.bernardomg.association.profile.domain.model.ContactChannel;
import com.bernardomg.association.profile.domain.model.Name;
import com.bernardomg.association.sponsor.domain.model.Sponsor;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

/**
 * Update sponsor entity mapper.
 */
public final class SponsorEntityMapper {

    public static final Sponsor toDomain(final ReadSponsorEntity entity) {
        final ProfileEntity              profile;
        final Name                       name;
        final Collection<ContactChannel> contactChannels;
        final AuditDetails               audit;

        profile = entity.getProfile();

        name = new Name(profile.getFirstName(), profile.getLastName(), Optional.ofNullable(profile.getNickname()));

        contactChannels = profile.getContactChannels()
            .stream()
            .map(ContactChannelEntityMapper::toDomain)
            .toList();

        audit = toDomain(profile.getAudit());
        return new Sponsor(Optional.ofNullable(profile.getIdentifier()), profile.getNumber(), name,
            Optional.ofNullable(profile.getBirthDate()), contactChannels, entity.getYears(),
            Optional.ofNullable(profile.getAddress()), Optional.ofNullable(profile.getComments()), profile.getTypes(),
            audit);
    }

    public static final Sponsor toDomain(final SponsorEntity entity) {
        final Name                       name;
        final Collection<ContactChannel> contactChannels;
        final AuditDetails               audit;

        name = new Name(entity.getProfile()
            .getFirstName(),
            entity.getProfile()
                .getLastName(),
            Optional.ofNullable(entity.getProfile()
                .getNickname()));

        contactChannels = entity.getProfile()
            .getContactChannels()
            .stream()
            .map(ContactChannelEntityMapper::toDomain)
            .toList();

        audit = toDomain(entity.getProfile()
            .getAudit());
        return new Sponsor(Optional.ofNullable(entity.getProfile()
            .getIdentifier()), entity.getProfile()
                .getNumber(),
            name, Optional.ofNullable(entity.getProfile()
                .getBirthDate()),
            contactChannels, entity.getYears(), Optional.ofNullable(entity.getProfile()
                .getAddress()),
            Optional.ofNullable(entity.getProfile()
                .getComments()),
            entity.getProfile()
                .getTypes(),
            audit);
    }

    public static final SponsorEntity toEntity(final Sponsor data,
            final Collection<ContactMethodEntity> contactMethods) {
        final SponsorEntity entity;
        final ProfileEntity profile;

        profile = new ProfileEntity();
        profile.setNumber(data.number());

        entity = new SponsorEntity();
        entity.setProfile(profile);
        profile.setFirstName(data.name()
            .firstName());
        profile.setLastName(data.name()
            .lastName());
        profile.setNickname(data.name()
            .nickname()
            .orElse(null));
        profile.setIdentifier(data.identifier()
            .orElse(null));
        profile.setBirthDate(data.birthDate()
            .orElse(null));
        profile.setAddress(data.address()
            .orElse(null));
        profile.setComments(data.comments()
            .orElse(null));

        profile.setContactChannels(ContactChannelEntityMapper.updateContactChannels(profile.getContactChannels(),
            data.contactChannels(), contactMethods));

        profile.setTypes(new HashSet<>(data.types()));

        entity.setYears(new ArrayList<>(data.years()));

        return entity;
    }

    public static final SponsorEntity toEntity(final SponsorEntity entity, final Sponsor data,
            final Collection<ContactMethodEntity> contactMethods) {
        final ProfileEntity profile;

        profile = entity.getProfile();
        profile.setFirstName(data.name()
            .firstName());
        profile.setLastName(data.name()
            .lastName());
        profile.setNickname(data.name()
            .nickname()
            .orElse(null));
        profile.setIdentifier(data.identifier()
            .orElse(null));
        profile.setBirthDate(data.birthDate()
            .orElse(null));
        profile.setAddress(data.address()
            .orElse(null));
        profile.setComments(data.comments()
            .orElse(null));

        profile.setContactChannels(ContactChannelEntityMapper.updateContactChannels(profile.getContactChannels(),
            data.contactChannels(), contactMethods));

        profile.setTypes(new HashSet<>(data.types()));

        entity.setYears(new ArrayList<>(data.years()));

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

    private SponsorEntityMapper() {
        super();
    }

}
