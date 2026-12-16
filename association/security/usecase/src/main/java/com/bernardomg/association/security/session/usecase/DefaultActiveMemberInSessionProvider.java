
package com.bernardomg.association.security.session.usecase;

import java.util.Objects;

import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.association.security.account.usecase.AccountProfileService;
import com.bernardomg.association.security.user.domain.model.UserProfile;

public final class DefaultActiveMemberInSessionProvider implements ActiveMemberInSessionProvider {

    private final AccountProfileService accountProfileService;

    private final MemberRepository      memberRepository;

    public DefaultActiveMemberInSessionProvider(final AccountProfileService accountProfileService,
            final MemberRepository memberRepository) {
        super();

        this.accountProfileService = Objects.requireNonNull(accountProfileService);
        this.memberRepository = Objects.requireNonNull(memberRepository);
    }

    @Override
    public final boolean isActiveMember() {
        return accountProfileService.getCurrentProfile()
            .map(UserProfile::number)
            .map(memberRepository::isActive)
            .orElse(false);
    }

}
