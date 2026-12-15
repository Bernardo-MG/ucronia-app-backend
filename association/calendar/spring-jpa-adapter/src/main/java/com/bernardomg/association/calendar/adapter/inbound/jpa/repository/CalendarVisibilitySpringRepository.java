
package com.bernardomg.association.calendar.adapter.inbound.jpa.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bernardomg.association.calendar.adapter.inbound.jpa.model.CalendarVisibilityEntity;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;

public interface CalendarVisibilitySpringRepository extends JpaRepository<CalendarVisibilityEntity, Long> {

    public Optional<CalendarVisibilityEntity> findByName(final CalendarVisibility name);

}
