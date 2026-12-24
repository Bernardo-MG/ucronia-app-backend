
package com.bernardomg.association.library.publisher.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.publisher.adapter.inbound.jpa.repository.PublisherSpringRepository;
import com.bernardomg.association.library.publisher.domain.model.Publisher;
import com.bernardomg.association.library.publisher.domain.repository.PublisherRepository;
import com.bernardomg.association.library.publisher.test.configuration.data.annotation.ValidPublisher;
import com.bernardomg.association.library.publisher.test.configuration.factory.Publishers;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaPublisherRepository - save")
class ITPublisherRepositorySaveAudit {

    @Autowired
    private PublisherRepository       repository;

    @Autowired
    private PublisherSpringRepository springRepository;

    @Test
    @DisplayName("When a publisher is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final Publisher publisher;
        final Publisher saved;

        // GIVEN
        publisher = Publishers.valid();

        // WHEN
        saved = repository.save(publisher);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is recorded")
            .isNotNull();
    }

    @Test
    @DisplayName("When a publisher is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final Publisher publisher;

        // GIVEN
        publisher = Publishers.valid();

        // WHEN
        repository.save(publisher);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new publisher has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the publisher name changes, then the original creation timestamp is preserved")
    @ValidPublisher
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Publisher publisher;
        final Instant   createdAt;

        // GIVEN
        publisher = Publishers.nameChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(publisher.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(publisher);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the publisher name changes, then the original creation timestamp is returned")
    @ValidPublisher
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Publisher publisher;
        final Publisher saved;
        final Instant   createdAt;

        // GIVEN
        publisher = Publishers.nameChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(publisher.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(publisher);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the publisher name changes, then the update timestamp is recorded")
    @ValidPublisher
    void testSave_Existing_UpdateAudit() {
        final Publisher publisher;

        // GIVEN
        publisher = Publishers.nameChange();

        // WHEN
        repository.save(publisher);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
