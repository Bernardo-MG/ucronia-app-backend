
package com.bernardomg.association.security.session.configuration;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.security.account.usecase.AccountProfileService;
import com.bernardomg.association.security.session.usecase.ActiveMemberInSessionProvider;
import com.bernardomg.association.security.session.usecase.DefaultActiveMemberInSessionProvider;

@AutoConfiguration
public class AssociationSecuritySessionAutoConfiguration {

    @Bean("activeMemberInSessionProvider")
    public ActiveMemberInSessionProvider getActiveMemberInSessionProvider(
            final AccountProfileService accountProfileService, final MemberRepository memberRepository) {
        return new DefaultActiveMemberInSessionProvider(accountProfileService, memberRepository);
    }

}
