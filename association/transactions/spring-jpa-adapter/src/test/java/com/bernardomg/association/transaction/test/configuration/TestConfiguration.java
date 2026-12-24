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

package com.bernardomg.association.transaction.test.configuration;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;

import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.JpaTransactionEvolutionRepository;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.JpaTransactionRepository;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.JpaTransactionSummaryRepository;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.JpaTransactionTypeRepository;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.MonthlyEvolutionSpringRepository;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.TransactionSpringRepository;
import com.bernardomg.association.transaction.adapter.inbound.jpa.repository.TransactionTypeSpringRepository;
import com.bernardomg.association.transaction.domain.repository.TransactionEvolutionRepository;
import com.bernardomg.association.transaction.domain.repository.TransactionRepository;
import com.bernardomg.association.transaction.domain.repository.TransactionSummaryRepository;
import com.bernardomg.association.transaction.domain.repository.TransactionTypeRepository;

@Configuration
@EnableJpaAuditing(modifyOnCreate = false)
@EnableJpaRepositories(basePackages = { "com.bernardomg.association.transaction.adapter.inbound.jpa",
        "com.bernardomg.security.adapter.inbound.jpa" })
@EntityScan(basePackages = { "com.bernardomg.association.transaction.adapter.inbound.jpa",
        "com.bernardomg.security.adapter.inbound.jpa" })
public class TestConfiguration {

    @Bean("authenticationTrustResolver")
    public AuthenticationTrustResolver getAuthenticationTrustResolver() {
        return new AuthenticationTrustResolverImpl();
    }

    @Bean("transactionEvolutionRepository")
    public TransactionEvolutionRepository
            getTransactionEvolutionRepository(final MonthlyEvolutionSpringRepository monthlyEvolutionRepository) {
        return new JpaTransactionEvolutionRepository(monthlyEvolutionRepository);
    }

    @Bean("transactionRepository")
    public TransactionRepository getTransactionRepository(final TransactionSpringRepository transactionSpringRepository,
            final TransactionTypeSpringRepository transactionTypeSpringRepository) {
        return new JpaTransactionRepository(transactionSpringRepository, transactionTypeSpringRepository);
    }

    @Bean("transactionSummaryRepository")
    public TransactionSummaryRepository
            getTransactionSummaryRepository(final MonthlyEvolutionSpringRepository monthlyEvolutionRepository) {
        return new JpaTransactionSummaryRepository(monthlyEvolutionRepository);
    }

    @Bean("transactionTypeRepository")
    public TransactionTypeRepository
            getTransactionTypeRepository(final TransactionTypeSpringRepository transactionTypeSpringRepository) {
        return new JpaTransactionTypeRepository(transactionTypeSpringRepository);
    }

}
