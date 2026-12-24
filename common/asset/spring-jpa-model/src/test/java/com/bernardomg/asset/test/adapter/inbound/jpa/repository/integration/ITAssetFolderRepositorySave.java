
package com.bernardomg.asset.test.adapter.inbound.jpa.repository.integration;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.asset.adapter.inbound.jpa.repository.AssetFolderSpringRepository;
import com.bernardomg.asset.domain.exception.AssetFolderNotExistingException;
import com.bernardomg.asset.domain.model.AssetFolder;
import com.bernardomg.asset.domain.repository.AssetFolderRepository;
import com.bernardomg.asset.test.configuration.TestApplication;
import com.bernardomg.asset.test.configuration.data.annotation.ValidFileFolder;
import com.bernardomg.asset.test.configuration.data.annotation.ValidFileFolderTree;
import com.bernardomg.asset.test.configuration.factory.AssetFolderConstants;
import com.bernardomg.asset.test.configuration.factory.AssetFolders;
import com.bernardomg.asset.test.configuration.factory.AssettFolderEntities;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaAssetFolderRepository - save")
class ITAssetFolderRepositorySave {

    @Autowired
    private AssetFolderRepository       repository;

    @Autowired
    private AssetFolderSpringRepository springRepository;

    @Test
    @DisplayName("When changing the name, then it is updated")
    @ValidFileFolder
    void testSave_Existing_ChangeName_Persisted() {
        // WHEN
        repository.save(AssetFolders.nameChange());

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When changing the name, then it is updated")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(AssettFolderEntities.nameChange());
    }

    @Test
    @DisplayName("When assigning a parent, then it is updated")
    @ValidFileFolderTree
    void testSave_Existing_ChangeParent_Persisted() {
        final AssetFolder saved;

        // WHEN
        saved = repository.save(AssetFolders.withParent());

        // THEN
        Assertions.assertThat(saved.parentNumber())
            .as("When assigning a parent, then it is updated")
            .contains(AssetFolderConstants.PARENT_NUMBER);
    }

    @Test
    @DisplayName("When removing a parent, then it is updated")
    @ValidFileFolderTree
    void testSave_Existing_RemoveParent_Persisted() {
        final AssetFolder folder;
        final AssetFolder saved;

        // GIVEN
        folder = new AssetFolder(AssetFolderConstants.CHILD_NUMBER, AssetFolderConstants.CHILD_NAME, Optional.empty());

        // WHEN
        saved = repository.save(folder);

        // THEN
        Assertions.assertThat(saved.parentNumber())
            .as("When removing a parent, then it is updated")
            .isEmpty();
    }

    @Test
    @DisplayName("When the parent folder does not exist, then saving fails")
    void testSave_MissingParent() {
        final AssetFolder      folder;
        final ThrowingCallable action;

        // GIVEN
        folder = AssetFolders.withParent();

        // WHEN
        action = () -> repository.save(folder);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing parent folder is reported")
            .isInstanceOf(AssetFolderNotExistingException.class);
    }

    @Test
    @DisplayName("When saving a new file folder, then it is persisted")
    void testSave_New_Persisted() {
        // WHEN
        repository.save(AssetFolders.toCreate());

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("When saving a new file folder, then it is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(AssettFolderEntities.valid());
    }

    @Test
    @DisplayName("When saving a new file folder, then it is returned")
    void testSave_New_Returned() {
        final AssetFolder saved;

        // WHEN
        saved = repository.save(AssetFolders.toCreate());

        // THEN
        Assertions.assertThat(saved)
            .as("When saving a new file folder, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(AssetFolders.valid());
    }

}
