
package com.bernardomg.association.profile.test.configuration.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.bernardomg.association.profile.adapter.inbound.jpa.model.ProfileEntity;

public interface ProfileVerificationRepository extends Repository<ProfileEntity, Long> {

    @Query("SELECT c.id FROM Profile p JOIN p.contactChannels c WHERE p.number = :number")
    public List<Long> findContactChannelIds(@Param("number") final Long number);

    @Query("SELECT p.audit.createdAt FROM Profile p WHERE p.number = :number")
    public Instant findCreatedAt(@Param("number") final Long number);

    @Query("SELECT p.audit.updatedAt FROM Profile p WHERE p.number = :number")
    public Instant findUpdatedAt(@Param("number") final Long number);

}
