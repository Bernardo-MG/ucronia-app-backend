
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
import com.bernardomg.asset.test.configuration.factory.Assets;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaAssetRepository - save")
class ITAssetRepositorySaveAudit {

    @Autowired
    private AssetRepository       repository;

    @Autowired
    private AssetSpringRepository springRepository;

    @Test
    @DisplayName("When an asset is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final Asset file;
        final Asset saved;

        // GIVEN
        file = Assets.publicAccess();

        // WHEN
        saved = repository.save(FILE, file);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When an asset is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final Asset file;

        // GIVEN
        file = Assets.publicAccess();

        // WHEN
        repository.save(FILE, file);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new asset has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the asset name changes, then the original creation timestamp is preserved in the database")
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
            .as("When the asset name changes, then the original creation timestamp is preserved in the database")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the asset name changes, then the original creation timestamp is returned")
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
            .as("When the asset name changes, then the original creation timestamp is returned")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the asset name changes, then the update timestamp is recorded")
    @PublicFile
    void testSave_Existing_UpdateAudit() {
        final Asset file;

        // GIVEN
        file = Assets.nameChange();

        // WHEN
        repository.save(FILE, file);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
