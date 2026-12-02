
package com.bernardomg.asset.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.asset.domain.repository.AssetFolderRepository;
import com.bernardomg.asset.test.configuration.TestApplication;
import com.bernardomg.asset.test.configuration.data.annotation.ValidFileFolder;
import com.bernardomg.asset.test.configuration.factory.AssetFolderConstants;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("AssetFolderRepository - exists")
class ITAssetFolderRepositoryExists {

    @Autowired
    private AssetFolderRepository repository;

    @Test
    @DisplayName("When there is an file folder, then it exists")
    @ValidFileFolder
    void testExists() {
        final boolean exists;

        // WHEN
        exists = repository.exists(AssetFolderConstants.NUMBER);

        // THEN
        Assertions.assertThat(exists)
            .as("When there is an file folder, then it exists")
            .isTrue();
    }

    @Test
    @DisplayName("When there is no data, then it doesn't exist")
    void testExists_NoData() {
        final boolean exists;

        // WHEN
        exists = repository.exists(AssetFolderConstants.NUMBER);

        // THEN
        Assertions.assertThat(exists)
            .as("When there is no data, then it doesn't exist")
            .isFalse();
    }

}
