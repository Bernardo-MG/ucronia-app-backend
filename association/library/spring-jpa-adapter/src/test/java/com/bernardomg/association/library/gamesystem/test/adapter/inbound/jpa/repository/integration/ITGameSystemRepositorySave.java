
package com.bernardomg.association.library.gamesystem.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.association.library.TestApplication;
import com.bernardomg.association.library.gamesystem.adapter.inbound.jpa.repository.GameSystemSpringRepository;
import com.bernardomg.association.library.gamesystem.domain.model.GameSystem;
import com.bernardomg.association.library.gamesystem.domain.repository.GameSystemRepository;
import com.bernardomg.association.library.gamesystem.test.configuration.data.annotation.ValidGameSystem;
import com.bernardomg.association.library.gamesystem.test.configuration.factory.GameSystemEntities;
import com.bernardomg.association.library.gamesystem.test.configuration.factory.GameSystems;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaGameSystemRepository - save")
class ITGameSystemRepositorySave {

    @Autowired
    private GameSystemRepository       repository;

    @Autowired
    private GameSystemSpringRepository springRepository;

    @Test
    @DisplayName("When a game system is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final GameSystem gameSystem;
        final GameSystem saved;

        // GIVEN
        gameSystem = GameSystems.valid();

        // WHEN
        saved = repository.save(gameSystem);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is recorded")
            .isNotNull();
    }

    @Test
    @DisplayName("When a game system is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final GameSystem gameSystem;

        // GIVEN
        gameSystem = GameSystems.valid();

        // WHEN
        repository.save(gameSystem);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new game system has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the game system name changes, then the original creation timestamp is preserved")
    @ValidGameSystem
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final GameSystem gameSystem;
        final Instant    createdAt;

        // GIVEN
        gameSystem = GameSystems.nameChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(gameSystem.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(gameSystem);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the game system name changes, then the original creation timestamp is returned")
    @ValidGameSystem
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final GameSystem gameSystem;
        final GameSystem saved;
        final Instant    createdAt;

        // GIVEN
        gameSystem = GameSystems.nameChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(gameSystem.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(gameSystem);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the game system name changes, then the update timestamp is recorded")
    @ValidGameSystem
    void testSave_Existing_UpdateAudit() {
        final GameSystem gameSystem;

        // GIVEN
        gameSystem = GameSystems.nameChange();

        // WHEN
        repository.save(gameSystem);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

    @Test
    @DisplayName("When the game system name is changed, then it is persisted")
    @ValidGameSystem
    void testSave_NameChange_Persisted() {
        final GameSystem gameSystem;

        // GIVEN
        gameSystem = GameSystems.nameChange();

        // WHEN
        repository.save(gameSystem);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the game system name is changed, then it is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(GameSystemEntities.nameChange());
    }

    @Test
    @DisplayName("When the game system name is changed, then it is returned")
    @ValidGameSystem
    void testSave_NameChange_Returned() {
        final GameSystem gameSystem;
        final GameSystem created;

        // GIVEN
        gameSystem = GameSystems.nameChange();

        // WHEN
        created = repository.save(gameSystem);

        // THEN
        Assertions.assertThat(created)
            .as("When the game system name is changed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(GameSystems.nameChange());
    }

    @Test
    @DisplayName("When saving, then a game system is persisted")
    void testSave_Persisted() {
        final GameSystem gameSystem;

        // GIVEN
        gameSystem = GameSystems.valid();

        // WHEN
        repository.save(gameSystem);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When saving, then a game system is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(GameSystemEntities.valid());
    }

    @Test
    @DisplayName("When saving, then the persisted game system is returned")
    void testSave_Returned() {
        final GameSystem gameSystem;
        final GameSystem created;

        // GIVEN
        gameSystem = GameSystems.valid();

        // WHEN
        created = repository.save(gameSystem);

        // THEN
        Assertions.assertThat(created)
            .as("When saving, then the persisted game system is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(GameSystems.valid());
    }

}
