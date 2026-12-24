
package com.bernardomg.settings.test.adapter.inbound.jpa.repository.integration;

import java.time.Instant;
import java.util.Objects;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.settings.TestApplication;
import com.bernardomg.settings.adapter.inbound.jpa.repository.SettingsSpringRepository;
import com.bernardomg.settings.domain.model.Setting;
import com.bernardomg.settings.domain.repository.SettingRepository;
import com.bernardomg.settings.test.configuration.data.annotation.CleanSetting;
import com.bernardomg.settings.test.configuration.data.annotation.IntegerSetting;
import com.bernardomg.settings.test.factory.Settings;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaSettingsRepository - save")
class ITSettingRepositorySaveAudit {

    @Autowired
    private SettingRepository        repository;

    @Autowired
    private SettingsSpringRepository settingSpringRepository;

    @Test
    @DisplayName("When a setting is created, then the creation timestamp is returned")
    @CleanSetting
    void testSave_Created_CreationAudit() {
        final Setting setting;
        final Setting saved;

        // GIVEN
        setting = Settings.intValue();

        // WHEN
        saved = repository.save(setting);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The creation timestamp is returned")
            .isNotNull();
    }

    @Test
    @DisplayName("When a setting is created, then the update timestamp is not set")
    @CleanSetting
    void testSave_Created_NoUpdateAudit() {
        final Setting setting;

        // GIVEN
        setting = Settings.intValue();

        // WHEN
        repository.save(setting);

        // THEN
        Assertions.assertThat(settingSpringRepository.findAll())
            .as("The new setting has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

    @Test
    @DisplayName("When the setting value changes, then the original creation timestamp is preserved")
    @CleanSetting
    @IntegerSetting
    void testSave_Existing_PreservesCreationAudit_PersistedData() {
        final Setting setting;
        final Instant createdAt;

        // GIVEN
        setting = Settings.floatValue();
        createdAt = Objects.requireNonNull(settingSpringRepository.findByCode(setting.code())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        repository.save(setting);

        // THEN
        Assertions.assertThat(settingSpringRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the setting value changes, then the original creation timestamp is returned")
    @CleanSetting
    @IntegerSetting
    void testSave_Existing_PreservesCreationAudit_ReturnedData() {
        final Setting setting;
        final Setting saved;
        final Instant createdAt;

        // GIVEN
        setting = Settings.floatValue();
        createdAt = Objects.requireNonNull(settingSpringRepository.findByCode(setting.code())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing record must have a creation timestamp");

        // WHEN
        saved = repository.save(setting);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The returned creation timestamp is unchanged")
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When the setting value changes, then the update timestamp is recorded")
    @CleanSetting
    @IntegerSetting
    void testSave_Existing_UpdateAudit() {
        final Setting setting;

        // GIVEN
        setting = Settings.floatValue();

        // WHEN
        repository.save(setting);

        // THEN
        Assertions.assertThat(settingSpringRepository.findAll())
            .as("The update timestamp is recorded")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}
