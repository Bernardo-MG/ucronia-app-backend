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

package com.bernardomg.association.fee.usecase.validation;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bernardomg.association.fee.domain.model.Fee;
import com.bernardomg.association.fee.domain.model.FeePayments;
import com.bernardomg.association.fee.domain.repository.FeeRepository;
import com.bernardomg.association.member.domain.model.Member;
import com.bernardomg.association.member.domain.repository.MemberRepository;
import com.bernardomg.validation.domain.model.FieldFailure;
import com.bernardomg.validation.validator.FieldRule;

/**
 * Checks that each requested month has a registered, unpaid fee.
 */
public final class FeePaymentsMonthsNotExistingRule implements FieldRule<FeePayments> {

    /**
     * Logger for the class.
     */
    private static final Logger    log = LoggerFactory.getLogger(FeePaymentsMonthsNotExistingRule.class);

    private final FeeRepository    feeRepository;

    private final MemberRepository memberRepository;

    public FeePaymentsMonthsNotExistingRule(final MemberRepository memberRepo, final FeeRepository feeRepo) {
        super();

        memberRepository = Objects.requireNonNull(memberRepo);
        feeRepository = Objects.requireNonNull(feeRepo);
    }

    @Override
    public final Optional<FieldFailure> check(final FeePayments payments) {
        final Optional<FieldFailure> failure;
        final FieldFailure           fieldFailure;
        final List<Instant>          paid    = new ArrayList<>();
        final List<Instant>          missing = new ArrayList<>();
        final Member                 member;

        member = memberRepository.findOne(payments.member())
            .get();
        // TODO: use a single query
        for (final Instant date : new LinkedHashSet<>(payments.months())) {
            final Optional<Fee> fee = feeRepository.findOne(member.number(), date);
            if (fee.isEmpty()) {
                missing.add(date);
            } else if (fee.get().paid()) {
                paid.add(date);
            }
        }
        if (!paid.isEmpty()) {
            log.error("Fees for dates {} are already paid", paid);
            fieldFailure = new FieldFailure("existing", "months[]", paid);
            failure = Optional.of(fieldFailure);
        } else if (!missing.isEmpty()) {
            log.error("Fees for dates {} are not registered", missing);
            fieldFailure = new FieldFailure("missing", "months[]", missing);
            failure = Optional.of(fieldFailure);
        } else {
            failure = Optional.empty();
        }

        return failure;
    }

}
