
package com.bernardomg.association.library.publisher.test.adapter.inbound.jpa.repository.integration;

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
import com.bernardomg.association.library.publisher.test.configuration.factory.PublisherEntities;
import com.bernardomg.association.library.publisher.test.configuration.factory.Publishers;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaPublisherRepository - save")
class ITPublisherRepositorySave {

    @Autowired
    private PublisherRepository       repository;

    @Autowired
    private PublisherSpringRepository springRepository;

    @Test
    @DisplayName("When the publisher name is changed, then it is updated")
    @ValidPublisher
    void testSave_NameChange_Persisted() {
        final Publisher publisher;

        // GIVEN
        publisher = Publishers.nameChange();

        // WHEN
        repository.save(publisher);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the publisher name is changed, then it is updated")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(PublisherEntities.nameChange());
    }

    @Test
    @DisplayName("When the publisher name is changed, then it is returned")
    @ValidPublisher
    void testSave_NameChange_Returned() {
        final Publisher publisher;
        final Publisher created;

        // GIVEN
        publisher = Publishers.nameChange();

        // WHEN
        created = repository.save(publisher);

        // THEN
        Assertions.assertThat(created)
            .as("When the publisher name is changed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Publishers.nameChange());
    }

    @Test
    @DisplayName("When saving, then a publisher is persisted")
    void testSave_Persisted() {
        final Publisher publisher;

        // GIVEN
        publisher = Publishers.valid();

        // WHEN
        repository.save(publisher);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When saving, then a publisher is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(PublisherEntities.valid());
    }

    @Test
    @DisplayName("When saving, then the persisted publisher is returned")
    void testSave_Returned() {
        final Publisher publisher;
        final Publisher created;

        // GIVEN
        publisher = Publishers.valid();

        // WHEN
        created = repository.save(publisher);

        // THEN
        Assertions.assertThat(created)
            .as("When saving, then the persisted publisher is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Publishers.valid());
    }

}
