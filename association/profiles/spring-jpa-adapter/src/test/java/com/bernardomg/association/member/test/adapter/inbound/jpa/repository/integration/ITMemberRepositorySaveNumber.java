
package com.bernardomg.association.member.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.TestApplication;
import com.bernardomg.association.fee.test.configuration.data.annotation.PositiveFeeType;
import com.bernardomg.association.member.domain.model.Member;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.member.test.configuration.data.annotation.ActiveMember;
import com.bernardomg.association.member.test.configuration.factory.Members;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaMemberRepository - save")
class ITMemberRepositorySaveNumber {

    @Autowired
    private MemberRepository repository;

    @Test
    @PositiveFeeType
    @ActiveMember
    @DisplayName("When an existing member is saved with a different member number, then its original number is retained")
    void testSave_ExistingMember_RetainsNumber() {
        final Member existing;
        final Member toSave;
        final Member saved;

        // GIVEN
        existing = repository.findOne(Members.active()
            .number())
            .orElseThrow();
        toSave = new Member(existing.identifier(), existing.number(), existing.memberNumber() + 1, existing.name(),
            existing.birthDate(), existing.contactChannels(), existing.address(), existing.comments(),
            existing.active(), existing.renew(), existing.feeType(), existing.types(), existing.audit());

        // WHEN
        saved = repository.save(toSave);

        // THEN
        Assertions.assertThat(saved.memberNumber())
            .as("The existing member number is retained")
            .isEqualTo(existing.memberNumber());
    }

}
