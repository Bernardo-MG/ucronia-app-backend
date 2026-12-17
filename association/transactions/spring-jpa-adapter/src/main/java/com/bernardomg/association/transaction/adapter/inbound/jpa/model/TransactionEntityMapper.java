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

package com.bernardomg.association.transaction.adapter.inbound.jpa.model;

import java.util.Optional;

import com.bernardomg.association.transaction.domain.model.Transaction;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

/**
 * Author repository mapper.
 */
public final class TransactionEntityMapper {

    public static final Transaction toDomain(final TransactionEntity transaction) {
        final AuditDetails   audit;
        final Optional<Long> transactionType;

        if (transaction.getTransactionType() == null) {
            transactionType = Optional.empty();
        } else {
            transactionType = Optional.ofNullable(transaction.getTransactionType()
                .getNumber());
        }

        audit = toDomain(transaction.getAudit());
        return new Transaction(transaction.getIndex(), transaction.getDate(), transaction.getAmount(),
            transaction.getDescription(), transactionType, audit);
    }

    public static final TransactionEntity toEntity(final Transaction transaction) {
        final TransactionEntity entity;

        entity = new TransactionEntity();
        entity.setIndex(transaction.index());
        entity.setDescription(transaction.description());
        entity.setDate(transaction.date());
        entity.setAmount(transaction.amount());

        return entity;
    }

    public static final TransactionEntity toEntity(final TransactionEntity entity, final Transaction transaction) {

        entity.setDescription(transaction.description());
        entity.setDate(transaction.date());
        entity.setAmount(transaction.amount());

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

    private TransactionEntityMapper() {
        super();
    }

}
