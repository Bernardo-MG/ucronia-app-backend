
package com.bernardomg.settings.test.adapter.inbound.jpa.repository.integration;

import java.util.Collection;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.settings.TestApplication;
import com.bernardomg.settings.adapter.inbound.jpa.model.SettingsEntity;
import com.bernardomg.settings.adapter.inbound.jpa.repository.SettingsSpringRepository;
import com.bernardomg.settings.domain.model.Setting;
import com.bernardomg.settings.domain.repository.SettingRepository;
import com.bernardomg.settings.test.configuration.data.annotation.CleanSetting;
import com.bernardomg.settings.test.configuration.data.annotation.IntegerSetting;
import com.bernardomg.settings.test.factory.SettingEntities;
import com.bernardomg.settings.test.factory.Settings;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("JpaSettingsRepository - saveAll")
class ITSettingRepositorySaveAll {

    @Autowired
    private SettingRepository        repository;

    @Autowired
    private SettingsSpringRepository settingSpringRepository;

    @Test
    @DisplayName("When saving a setting, then it is persisted")
    @CleanSetting
    @IntegerSetting
    void testSaveAll_ChangeAmount_Persisted() {
        final Setting                    setting;
        final Collection<SettingsEntity> settings;

        // GIVEN
        setting = Settings.intValue();

        // WHEN
        repository.saveAll(List.of(setting));

        // THEN
        settings = settingSpringRepository.findAll();

        Assertions.assertThat(settings)
            .as("The setting is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(SettingEntities.intValue());
    }

    @Test
    @DisplayName("When saving a setting, then it is returned")
    @IntegerSetting
    void testSaveAll_ChangeAmount_Returned() {
        final Setting             setting;
        final Collection<Setting> created;

        // GIVEN
        setting = Settings.intValue();

        // WHEN
        created = repository.saveAll(List.of(setting));

        // THEN
        Assertions.assertThat(created)
            .as("The saved setting is returned")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Settings.intValue());
    }

    @Test
    @DisplayName("When no data is received, then nothing is saved")
    @IntegerSetting
    void testSaveAll_Empty() {
        final Collection<Setting> created;

        // WHEN
        created = repository.saveAll(List.of());

        // THEN
        Assertions.assertThat(created)
            .as("When no data is received, then nothing is saved")
            .isEmpty();
    }

    @Test
    @DisplayName("When a batch contains an existing and a new setting, then both settings are persisted")
    @CleanSetting
    @IntegerSetting
    void testSaveAll_ExistingAndNew_Persisted() {
        final Setting                    existing;
        final Setting                    added;
        final Collection<SettingsEntity> persisted;

        // GIVEN
        existing = Settings.floatValue();
        added = Settings.first();

        // WHEN
        repository.saveAll(List.of(existing, added));

        // THEN
        persisted = settingSpringRepository.findAll();

        Assertions.assertThat(persisted)
            .as("The updated and the new setting are persisted")
            .extracting(SettingsEntity::getValue)
            .containsExactlyInAnyOrder(existing.value(), added.value());
    }

    @Test
    @DisplayName("When a batch contains an existing and a new setting, then both settings are returned")
    @CleanSetting
    @IntegerSetting
    void testSaveAll_ExistingAndNew_Returned() {
        final Setting             existing;
        final Setting             added;
        final Collection<Setting> saved;

        // GIVEN
        existing = Settings.floatValue();
        added = Settings.first();

        // WHEN
        saved = repository.saveAll(List.of(existing, added));

        // THEN
        Assertions.assertThat(saved)
            .as("Both the updated and the new setting are returned")
            .extracting(Setting::code)
            .containsExactly(existing.code(), added.code());
    }

    @Test
    @DisplayName("When no setting exists, then the new setting is persisted")
    @CleanSetting
    void testSaveAll_Persisted() {
        final Setting                    setting;
        final Collection<SettingsEntity> settings;

        // GIVEN
        setting = Settings.intValue();

        // WHEN
        repository.saveAll(List.of(setting));

        // THEN
        settings = settingSpringRepository.findAll();

        Assertions.assertThat(settings)
            .as("The new setting is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(SettingEntities.intValue());
    }

}
