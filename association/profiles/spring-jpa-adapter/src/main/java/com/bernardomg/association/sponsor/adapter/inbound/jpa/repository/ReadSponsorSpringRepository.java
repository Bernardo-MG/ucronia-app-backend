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

package com.bernardomg.association.sponsor.adapter.inbound.jpa.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bernardomg.association.sponsor.adapter.inbound.jpa.model.ReadSponsorEntity;

public interface ReadSponsorSpringRepository
        extends JpaRepository<ReadSponsorEntity, Long>, JpaSpecificationExecutor<ReadSponsorEntity> {

    @Modifying
    @Query("""
            DELETE FROM Profile p
            WHERE p.number = :number
              AND p.id IN (SELECT g.id FROM ReadSponsor g)
            """)
    public void deleteByNumber(@Param("number") final Long number);

    public boolean existsByProfileIdentifier(final String identifier);

    @Query("""
            SELECT CASE WHEN COUNT(g) > 0 THEN TRUE ELSE FALSE END AS exists
            FROM ReadSponsor g
            WHERE g.profile.number != :number
              AND g.profile.identifier = :identifier
            """)
    public boolean existsByIdentifierForAnother(@Param("number") final Long number,
            @Param("identifier") final String identifier);

    public boolean existsByProfileNumber(final Long number);

    @Override
    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public List<ReadSponsorEntity> findAll();

    @Override
    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Page<ReadSponsorEntity> findAll(final Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Page<ReadSponsorEntity> findAll(final Specification<ReadSponsorEntity> spec, final Pageable pageable);

    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Optional<ReadSponsorEntity> findByProfileNumber(final Long number);

    @Query("SELECT COALESCE(MAX(p.number), 0) + 1 FROM Profile p")
    public Long findNextNumber();

}
