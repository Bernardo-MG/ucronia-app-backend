
package com.bernardomg.asset.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.asset.adapter.inbound.jpa.repository.AssetFolderSpringRepository;
import com.bernardomg.asset.domain.model.AssetFolder;
import com.bernardomg.asset.domain.repository.AssetFolderRepository;
import com.bernardomg.asset.test.configuration.TestApplication;
import com.bernardomg.asset.test.configuration.data.annotation.ValidFileFolder;
import com.bernardomg.asset.test.configuration.factory.AssetFolders;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaAssetFolderRepository - save")
class ITAssetFolderRepositorySaveAudit {

    @Autowired
    private AssetFolderRepository       repository;

    @Autowired
    private AssetFolderSpringRepository springRepository;

    @Test
    @DisplayName("When an asset folder is created, then the creation timestamp is returned")
    void testSave_Created_CreationAudit() {
        final AssetFolder folder;
        final AssetFolder saved;

        // GIVEN
        folder = AssetFolders.toCreate();

        // WHEN
        saved = repository.save(folder);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When an asset folder is created, then the creation timestamp is recorded")
    void testSave_Created_CreationAudit_PersistedData() {
        final AssetFolder folder;

        // GIVEN
        folder = AssetFolders.toCreate();

        // WHEN
        repository.save(folder);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The creation timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isNotNull();
    }

    @Test
    @DisplayName("When an asset folder is created, then the update timestamp is not set")
    void testSave_Created_NoUpdateAudit() {
        final AssetFolder folder;

        // GIVEN
        folder = AssetFolders.toCreate();

        // WHEN
        repository.save(folder);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new asset folder has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the asset folder name changes, then the original creation timestamp is preserved")
    @ValidFileFolder
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final AssetFolder folder;
        final Instant     createdAt;

        // GIVEN
        folder = AssetFolders.nameChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(folder.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(folder);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the asset folder name changes, then the original creation timestamp is returned")
    @ValidFileFolder
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final AssetFolder folder;
        final AssetFolder saved;
        final Instant     createdAt;

        // GIVEN
        folder = AssetFolders.nameChange();
        createdAt = Objects.requireNonNull(springRepository.findByNumber(folder.number())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(folder);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the asset folder name changes, then the update timestamp is recorded")
    @ValidFileFolder
    void testSave_Existing_UpdateAudit() {
        final AssetFolder folder;

        // GIVEN
        folder = AssetFolders.nameChange();

        // WHEN
        repository.save(folder);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
