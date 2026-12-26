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

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.bernardomg.association.member.adapter.inbound.jpa.model.MemberEntity;
import com.bernardomg.association.member.adapter.inbound.jpa.model.MembershipEvolutionMonthEntity;

public interface MemberSpringRepository
        extends JpaRepository<MemberEntity, Long>, JpaSpecificationExecutor<MemberEntity> {

    @Modifying
    @Query("""
            DELETE FROM Profile p
            WHERE p.number = :number
              AND p.id IN (SELECT m.id FROM Member m)
            """)
    public void deleteByNumber(@Param("number") final Long number);

    @Query("""
            SELECT CASE WHEN COUNT(m) > 0 THEN TRUE ELSE FALSE END AS exists
            FROM Member m
            WHERE m.profile.number != :number
              AND m.profile.identifier = :identifier
            """)
    public boolean existsByIdentifierForAnother(@Param("number") final Long number,
            @Param("identifier") final String identifier);

    public boolean existsByProfileIdentifier(final String identifier);

    public boolean existsByProfileNumber(final Long number);

    @Query("""
            select m.active
            from Member m
            where m.profile.number = :number
            """)
    public Boolean findActiveByNumber(@Param("number") Long number);

    @Override
    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public List<MemberEntity> findAll();

    @Override
    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Page<MemberEntity> findAll(final Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Page<MemberEntity> findAll(final Specification<MemberEntity> spec, final Pageable pageable);

    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Collection<MemberEntity> findAllByRenewTrue();

    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    @Query("""
            SELECT m
            FROM Member m
            WHERE m.active != m.renew
            """)
    public Collection<MemberEntity> findAllWithRenewalMismatch();

    @EntityGraph(attributePaths = "profile", type = EntityGraph.EntityGraphType.LOAD)
    public Optional<MemberEntity> findByProfileNumber(final Long number);

    @Query("SELECT COALESCE(MAX(m.memberNumber), 0) + 1 FROM Member m")
    public Long findNextAvailableNumber();

    @Transactional(propagation = Propagation.MANDATORY)
    public default Long findNextNumber() {
        lockNumberGeneration();
        return findNextAvailableNumber();
    }

    @Query("""
            SELECT new com.bernardomg.association.member.adapter.inbound.jpa.model.MembershipEvolutionMonthEntity(
              f.month,
              COUNT(f)
            )
            FROM Fee f
            WHERE f.month >= COALESCE(:from, f.month)
              AND f.month <= COALESCE(:to,   f.month)
            GROUP BY f.month
            """)
    public Collection<MembershipEvolutionMonthEntity> getMonthlyMembershipEvolution(@Param("from") final Instant from,
            @Param("to") final Instant to, final Sort sort);

    @Transactional(propagation = Propagation.MANDATORY)
    @Query(value = "SELECT 1 FROM pg_advisory_xact_lock(1128352844, 12)", nativeQuery = true)
    public Integer lockNumberGeneration();

}
