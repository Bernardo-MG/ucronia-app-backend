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

package com.bernardomg.association.member.adapter.inbound.jpa.repository;

import java.util.Collection;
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

import com.bernardomg.association.member.adapter.inbound.jpa.model.ReadMemberEntity;

public interface ReadMemberSpringRepository
        extends JpaRepository<ReadMemberEntity, Long>, JpaSpecificationExecutor<ReadMemberEntity> {

    @Modifying
    @Query("""
            DELETE FROM Profile p
            WHERE p.number = :number
              AND p.id IN (SELECT m.id FROM ReadMember m)
            """)
    public void deleteByNumber(@Param("number") final Long number);

    public boolean existsByProfileIdentifier(final String identifier);

    @Query("""
            SELECT CASE WHEN COUNT(m) > 0 THEN TRUE ELSE FALSE END AS exists
            FROM ReadMember m
            WHERE m.profile.number != :number
              AND m.profile.identifier = :identifier
            """)
    public boolean existsByIdentifierForAnother(@Param("number") final Long number,
            @Param("identifier") final String identifier);

    public boolean existsByProfileNumber(final Long number);

    @Query("""
            select m.active
            from ReadMember m
            where m.profile.number = :number
            """)
    public Boolean findActiveByNumber(@Param("number") Long number);

    @Override
    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public List<ReadMemberEntity> findAll();

    @Override
    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Page<ReadMemberEntity> findAll(final Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Page<ReadMemberEntity> findAll(final Specification<ReadMemberEntity> spec, final Pageable pageable);

    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Collection<ReadMemberEntity> findAllByRenewTrue();

    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    @Query("""
            SELECT m
            FROM ReadMember m
            WHERE m.active != m.renew
            """)
    public Collection<ReadMemberEntity> findAllWithRenewalMismatch();

    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Optional<ReadMemberEntity> findByProfileNumber(final Long number);

}
