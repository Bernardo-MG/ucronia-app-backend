
package com.bernardomg.asset.test.adapter.inbound.jpa.repository.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.asset.adapter.inbound.jpa.repository.AssetFolderSpringRepository;
import com.bernardomg.asset.domain.repository.AssetFolderRepository;
import com.bernardomg.asset.test.configuration.TestApplication;
import com.bernardomg.asset.test.configuration.data.annotation.ValidFileFolder;
import com.bernardomg.asset.test.configuration.factory.AssetFolderConstants;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("AssetFolderRepository - delete")
class ITAssetFolderRepositoryDelete {

    @Autowired
    private AssetFolderRepository       repository;

    @Autowired
    private AssetFolderSpringRepository springRepository;

    @Test
    @DisplayName("When there is an file folder, then it is deleted")
    @ValidFileFolder
    void testDelete() {
        // WHEN
        repository.delete(AssetFolderConstants.NUMBER);

        // THEN
        Assertions.assertThat(springRepository.count())
            .as("When there is an file folder, then it is deleted")
            .isZero();
    }

    @Test
    @DisplayName("When there is no data, then nothing is deleted")
    void testDelete_NoData() {
        // WHEN
        repository.delete(AssetFolderConstants.NUMBER);

        // THEN
        Assertions.assertThat(springRepository.count())
            .as("When there is no data, then nothing is deleted")
            .isZero();
    }

}
