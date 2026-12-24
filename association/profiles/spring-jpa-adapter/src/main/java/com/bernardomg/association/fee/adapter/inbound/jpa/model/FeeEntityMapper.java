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

package com.bernardomg.association.fee.adapter.inbound.jpa.model;

import java.util.Optional;

import com.bernardomg.association.fee.domain.model.Fee;
import com.bernardomg.association.fee.domain.model.Fee.Transaction;
import com.bernardomg.association.fee.domain.model.FeeType;
import com.bernardomg.association.profile.adapter.inbound.jpa.model.ProfileEntity;
import com.bernardomg.association.profile.domain.model.Name;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

/**
 * Fee repository mapper.
 */
public final class FeeEntityMapper {

    public static final Fee toDomain(final FeeEntity entity) {
        final Transaction  transaction;
        final Name         name;
        final Fee          fee;
        final FeeType      feeType;
        final AuditDetails audit;

        name = new Name(entity.getMember()
            .getFirstName(),
            entity.getMember()
                .getLastName(),
            Optional.ofNullable(entity.getMember()
                .getNickname()));

        feeType = new FeeType(entity.getFeeType()
            .getNumber(),
            entity.getFeeType()
                .getName(),
            entity.getFeeType()
                .getAmount());
        audit = toDomain(entity.getAudit());
        if (entity.getPaid()) {
            if (entity.getTransaction() == null) {
                fee = Fee.paid(entity.getMonth(), entity.getMember()
                    .getNumber(), name, feeType, audit);
            } else {
                transaction = new Fee.Transaction(entity.getTransaction()
                    .getIndex(),
                    entity.getTransaction()
                        .getDate());
                fee = Fee.paid(entity.getMonth(), entity.getMember()
                    .getNumber(), name, feeType, transaction, audit);
            }
        } else {
            fee = Fee.unpaid(entity.getMonth(), entity.getMember()
                .getNumber(), name, feeType, audit);
        }

        return fee;
    }

    public static final FeeEntity toEntity(final Fee fee, final ProfileEntity member, final FeeTypeEntity feeType,
            final Optional<FeeTransactionEntity> transaction) {
        final FeeEntity entity;
        final Boolean   paid;

        if (transaction.isEmpty()) {
            paid = fee.paid();
        } else {
            paid = true;
        }

        entity = new FeeEntity();
        entity.setMember(member);
        entity.setMonth(fee.month());
        entity.setPaid(paid);
        entity.setFeeType(feeType);
        entity.setTransaction(transaction.orElse(null));

        return entity;
    }

    public static final FeeEntity toEntity(final FeeEntity entity, final ProfileEntity member,
            final FeeTypeEntity feeType, final Optional<FeeTransactionEntity> transaction) {
        final Boolean paid;

        if (transaction.isEmpty()) {
            paid = entity.getPaid();
        } else {
            paid = true;
        }

        entity.setMember(member);
        entity.setPaid(paid);
        entity.setFeeType(feeType);
        entity.setTransaction(transaction.orElse(null));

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

    private FeeEntityMapper() {
        super();
    }

}
