
package com.bernardomg.asset.test.adapter.inbound.jpa.repository.integration;

import static com.bernardomg.asset.domain.model.AssetType.FILE;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.asset.adapter.inbound.jpa.repository.AssetSpringRepository;
import com.bernardomg.asset.domain.exception.AssetFolderNotExistingException;
import com.bernardomg.asset.domain.model.Asset;
import com.bernardomg.asset.domain.repository.AssetRepository;
import com.bernardomg.asset.test.configuration.TestApplication;
import com.bernardomg.asset.test.configuration.data.annotation.PublicFile;
import com.bernardomg.asset.test.configuration.factory.AssetEntities;
import com.bernardomg.asset.test.configuration.factory.Assets;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaAssetRepository - save")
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
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(AssetEntities.nameChange());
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
    @DisplayName("When the asset folder does not exist, then saving fails")
    void testSave_MissingFolder() {
        final Asset            file;
        final ThrowingCallable action;

        // GIVEN
        file = Assets.publicAccessInFolder();

        // WHEN
        action = () -> repository.save(FILE, file);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing folder is reported")
            .isInstanceOf(AssetFolderNotExistingException.class);
    }

    @Test
    @DisplayName("When saving, then an file is persisted")
    void testSave_Persisted() {
        // WHEN
        repository.save(FILE, Assets.publicAccess());

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When saving, then an file is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(AssetEntities.publicAccess());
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
