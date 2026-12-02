
package com.bernardomg.asset.test.adapter.inbound.jpa.repository.integration;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.asset.domain.model.AssetFolder;
import com.bernardomg.asset.domain.repository.AssetFolderRepository;
import com.bernardomg.asset.test.configuration.TestApplication;
import com.bernardomg.asset.test.configuration.data.annotation.ValidFileFolder;
import com.bernardomg.asset.test.configuration.factory.AssetFolderConstants;
import com.bernardomg.asset.test.configuration.factory.AssetFolders;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("AssetFolderRepository - findOne")
class ITAssetFolderRepositoryFindOne {

    @Autowired
    private AssetFolderRepository repository;

    @Test
    @DisplayName("When there is an file folder, then it is returned")
    @ValidFileFolder
    void testFindOne() {
        final Optional<AssetFolder> folder;

        // WHEN
        folder = repository.findOne(AssetFolderConstants.NUMBER);

        // THEN
        Assertions.assertThat(folder)
            .as("When there is an file folder, then it is returned")
            .get()
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(AssetFolders.valid());
    }

    @Test
    @DisplayName("When there is no data, then nothing is returned")
    void testFindOne_NoData() {
        final Optional<AssetFolder> folder;

        // WHEN
        folder = repository.findOne(AssetFolderConstants.NUMBER);

        // THEN
        Assertions.assertThat(folder)
            .as("When there is no data, then nothing is returned")
            .isEmpty();
    }

}
