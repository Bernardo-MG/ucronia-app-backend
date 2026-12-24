
package com.bernardomg.association.fee.test.adapter.inbound.jpa.model.unit;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bernardomg.association.fee.adapter.inbound.jpa.model.FeeAssignedProfileEntity;

@DisplayName("FeeAssignedProfileEntity - hashCode")
class TestFeeAssignedProfileEntityHashCode {

    @Test
    @DisplayName("When two assigned profiles share an identifier, then their hash codes match")
    void testHashCode_SameIdentifier() {
        final FeeAssignedProfileEntity first;
        final FeeAssignedProfileEntity second;
        final int                      hashCode;

        // GIVEN
        first = new FeeAssignedProfileEntity();
        first.setId(1L);
        first.setUsername("first");

        second = new FeeAssignedProfileEntity();
        second.setId(1L);
        second.setUsername("second");

        // WHEN
        hashCode = first.hashCode();

        // THEN
        Assertions.assertThat(hashCode)
            .as("Entities with the same identifier have the same hash code")
            .isEqualTo(second.hashCode());
    }

}
