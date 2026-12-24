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

package com.bernardomg.association.member.adapter.inbound.jpa.model;

import java.util.Collection;
import java.util.Optional;

import com.bernardomg.association.member.domain.model.Member;
import com.bernardomg.association.member.domain.model.Member.FeeType;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactChannelEntityMapper;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactMethodEntity;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ProfileEntity;
import com.bernardomg.association.profile.domain.model.ContactChannel;
import com.bernardomg.association.profile.domain.model.Name;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

/**
 * Member entity mapper.
 */
public final class MemberEntityMapper {

    public static final Member toDomain(final MemberEntity entity) {
        final FeeType                    feeType;
        final ProfileEntity              profile;
        final Name                       name;
        final Collection<ContactChannel> contactChannels;
        final AuditDetails               audit;

        feeType = new FeeType(entity.getFeeType()
            .getNumber(),
            entity.getFeeType()
                .getName(),
            entity.getFeeType()
                .getAmount());

        profile = entity.getProfile();

        name = new Name(profile.getFirstName(), profile.getLastName(), Optional.ofNullable(profile.getNickname()));

        contactChannels = profile.getContactChannels()
            .stream()
            .map(ContactChannelEntityMapper::toDomain)
            .toList();

        audit = toDomain(profile.getAudit());
        return new Member(Optional.ofNullable(profile.getIdentifier()), profile.getNumber(), entity.getMemberNumber(),
            name, Optional.ofNullable(profile.getBirthDate()), contactChannels,
            Optional.ofNullable(profile.getAddress()), Optional.ofNullable(profile.getComments()), entity.getActive(),
            entity.getRenew(), feeType, profile.getTypes(), audit);
    }

    public static final MemberEntity toEntity(final MemberEntity entity, final Member data,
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

        entity.setActive(data.active());
        entity.setRenew(data.renew());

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

    private MemberEntityMapper() {
        super();
    }

}
