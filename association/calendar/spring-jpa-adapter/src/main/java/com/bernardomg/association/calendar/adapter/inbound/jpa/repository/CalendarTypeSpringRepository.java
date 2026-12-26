
package com.bernardomg.association.calendar.adapter.inbound.jpa.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarTypeEntity;

import jakarta.transaction.Transactional;

public interface CalendarTypeSpringRepository extends JpaRepository<CalendarTypeEntity, Long> {

    public boolean existsByNumber(final long number);

    public Optional<CalendarTypeEntity> findByNumber(Long number);

    @Query("SELECT COALESCE(MAX(t.number), 0) + 1 FROM CalendarType t")
    public Long findNextAvailableNumber();

    @Transactional(Transactional.TxType.MANDATORY)
    public default Long findNextNumber() {
        lockNumberGeneration();
        return findNextAvailableNumber();
    }

    // Serialize calendar type number allocation until the transaction ends.
    @Query(value = "SELECT 1 FROM pg_advisory_xact_lock(1128352844, 2)", nativeQuery = true)
    public Integer lockNumberGeneration();

}
