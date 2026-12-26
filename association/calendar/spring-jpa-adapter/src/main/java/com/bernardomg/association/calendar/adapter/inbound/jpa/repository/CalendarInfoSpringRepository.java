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

package com.bernardomg.association.calendar.adapter.inbound.jpa.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarInfoEntity;

public interface CalendarInfoSpringRepository
        extends JpaRepository<CalendarInfoEntity, Long>, JpaSpecificationExecutor<CalendarInfoEntity> {

    public boolean existsByNumber(final long number);

    @Query(value = """
            SELECT info
            FROM CalendarInfo info
            LEFT JOIN info.calendarDates date
            GROUP BY info
            ORDER BY min(date.start) ASC
            """)
    public Page<CalendarInfoEntity> findAllOrderByFirstDate(final Pageable pageable);

    @Query(value = """
            SELECT info
            FROM CalendarInfo info
            LEFT JOIN info.calendarDates date
            GROUP BY info
            ORDER BY min(date.start) ASC
            """)
    public Page<CalendarInfoEntity> findAllOrderByFirstDate(final Specification<CalendarInfoEntity> spec,
            final Pageable pageable);

    public Optional<CalendarInfoEntity> findByNumber(final long number);

    @Query("SELECT COALESCE(MAX(a.number), 0) + 1 FROM CalendarInfo a")
    public Long findNextAvailableNumber();

    @Transactional(propagation = Propagation.MANDATORY)
    public default Long findNextNumber() {
        lockNumberGeneration();
        return findNextAvailableNumber();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    @Query(value = "SELECT 1 FROM pg_advisory_xact_lock(1128352844, 1)", nativeQuery = true)
    public Integer lockNumberGeneration();

}
