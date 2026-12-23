
package com.bernardomg.settings.test.adapter.inbound.jpa.repository.integration;

import java.util.Collection;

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
@DisplayName("SettingRepository - save")
class ITSettingRepositorySave {

    @Autowired
    private SettingRepository        repository;

    @Autowired
    private SettingsSpringRepository settingSpringRepository;

    @Test
    @DisplayName("When saving a setting, then it is persisted")
    @CleanSetting
    @IntegerSetting
    void testSave_ChangeAmount_Persisted() {
        final Setting                    setting;
        final Collection<SettingsEntity> settings;

        // GIVEN
        setting = Settings.intValue();

        // WHEN
        repository.save(setting);

        // THEN
        settings = settingSpringRepository.findAll();

        Assertions.assertThat(settings)
            .as("When saving a setting, then it is persisted")
            .usingRecursiveFieldByFieldElementComparatorIgnoringFields("id", "audit")
            .containsExactly(SettingEntities.intValue());
    }

    @Test
    @DisplayName("When saving a setting, then it is returned")
    @IntegerSetting
    void testSave_ChangeAmount_Returned() {
        final Setting setting;
        final Setting created;

        // GIVEN
        setting = Settings.intValue();

        // WHEN
        created = repository.save(setting);

        // THEN
        Assertions.assertThat(created)
            .as("When saving a setting, then it is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Settings.intValue());
    }

    @Test
    @DisplayName("When no setting exists, then the new setting is persisted")
    @CleanSetting
    void testSave_Persisted() {
        final Setting                    setting;
        final Collection<SettingsEntity> settings;

        // GIVEN
        setting = Settings.intValue();

        // WHEN
        repository.save(setting);

        // THEN
        settings = settingSpringRepository.findAll();

        Assertions.assertThat(settings)
            .as("When no setting exists, then the new setting is persisted")
            .usingRecursiveFieldByFieldElementComparatorIgnoringFields("id", "audit")
            .containsExactly(SettingEntities.intValue());
    }

}
