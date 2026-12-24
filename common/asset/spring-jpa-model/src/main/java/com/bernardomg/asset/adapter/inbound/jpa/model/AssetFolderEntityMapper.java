
package com.bernardomg.asset.adapter.inbound.jpa.model;

import java.util.Optional;

import com.bernardomg.asset.domain.model.AssetFolder;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

public final class AssetFolderEntityMapper {

    public static AssetFolder toDomain(final AssetFolderEntity entity) {
        final Optional<Long> parent;

        if (entity.getParent() == null) {
            parent = Optional.empty();
        } else {
            parent = Optional.of(entity.getParent()
                .getNumber());
        }

        return new AssetFolder(entity.getNumber(), entity.getName(), parent, toDomain(entity.getAudit()));
    }

    private static AuditUser toAuditDomain(final AuditUserEntity user) {
        final AuditUser auditUser;

        if (user == null) {
            auditUser = null;
        } else {
            auditUser = new AuditUser(user.getEmail(), user.getUsername(), user.getName());
        }

        return auditUser;
    }

    private static AuditDetails toDomain(final AuditMetadata audit) {
        final AuditDetails auditDetails;

        if (audit == null) {
            auditDetails = new AuditDetails();
        } else {
            auditDetails = new AuditDetails(audit.getCreatedAt(), toAuditDomain(audit.getCreatedBy()),
                audit.getUpdatedAt(), toAuditDomain(audit.getUpdatedBy()));
        }

        return auditDetails;
    }

    private AssetFolderEntityMapper() {
        super();
    }

}
