
package com.bernardomg.asset.test.adapter.inbound.jpa.repository.integration;

import static com.bernardomg.asset.domain.model.AssetType.FILE;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.asset.adapter.inbound.jpa.model.AssetEntity;
import com.bernardomg.asset.adapter.inbound.jpa.repository.AssetSpringRepository;
import com.bernardomg.asset.domain.model.Asset;
import com.bernardomg.asset.domain.repository.AssetRepository;
import com.bernardomg.asset.test.configuration.TestApplication;
import com.bernardomg.asset.test.configuration.data.annotation.PublicFile;
import com.bernardomg.asset.test.configuration.factory.AssetEntities;
import com.bernardomg.asset.test.configuration.factory.Assets;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("AssetRepository - save")
class ITAssetRepositorySave {

    @Autowired
    private AssetRepository       repository;

    @Autowired
    private AssetSpringRepository springRepository;

    @Test
    @DisplayName("When the file name is changed, then it is updated")
    @PublicFile
    void testSave_Existing_ChangeName_Persisted() {
        final Asset file;

        // GIVEN
        file = Assets.nameChange();

        // WHEN
        repository.save(FILE, file);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When the file name is changed, then it is updated")
            .usingRecursiveFieldByFieldElementComparatorIgnoringFields("id", "audit")
            .containsExactly(AssetEntities.nameChange());
    }

    @Test
    @DisplayName("When the file name is changed, then it is returned")
    @PublicFile
    void testSave_Existing_ChangeName_Returned() {
        final Asset file;
        final Asset saved;

        // GIVEN
        file = Assets.nameChange();

        // WHEN
        saved = repository.save(FILE, file);

        // THEN
        Assertions.assertThat(saved)
            .as("When the file name is changed, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Assets.nameChange());
    }

    @Test
    @DisplayName("When updating, then the original creation timestamp is preserved in the database")
    @PublicFile
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Asset                 file;
        final AssetEntity           existing;
        final Instant               createdAt;
        final Iterable<AssetEntity> entities;

        // GIVEN
        file = Assets.nameChange();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(FILE, file);

        // THEN
        entities = springRepository.findAll();

        Assertions.assertThat(entities)
            .as("When updating, then the original creation timestamp is preserved in the database")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When updating, then the original creation timestamp is returned")
    @PublicFile
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Asset       file;
        final AssetEntity existing;
        final Instant     createdAt;
        final Asset       saved;

        // GIVEN
        file = Assets.nameChange();
        existing = springRepository.findAll()
            .iterator()
            .next();
        createdAt = Objects.requireNonNull(existing.getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(FILE, file);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("When updating, then the original creation timestamp is returned")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When saving, then an file is persisted")
    void testSave_Persisted() {
        // WHEN
        repository.save(FILE, Assets.publicAccess());

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When saving, then an file is persisted")
            .usingRecursiveFieldByFieldElementComparatorIgnoringFields("id", "audit")
            .containsExactly(AssetEntities.publicAccess());
    }

    @Test
    @DisplayName("When saving, then the persisted file is returned")
    void testSave_Returned() {
        final Asset saved;

        // WHEN
        saved = repository.save(FILE, Assets.publicAccess());

        // THEN
        Assertions.assertThat(saved)
            .as("When saving, then the persisted file is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Assets.publicAccess());
    }

}
