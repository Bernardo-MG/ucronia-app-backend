
package com.bernardomg.settings.test.adapter.inbound.jpa.repository.integration;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bernardomg.settings.TestApplication;
import com.bernardomg.settings.domain.model.Setting;
import com.bernardomg.settings.domain.repository.SettingRepository;
import com.bernardomg.settings.test.configuration.data.annotation.FloatSetting;
import com.bernardomg.settings.test.configuration.data.annotation.IntegerSetting;
import com.bernardomg.settings.test.configuration.data.annotation.StringSetting;
import com.bernardomg.settings.test.factory.SettingConstants;
import com.bernardomg.settings.test.factory.Settings;
import com.bernardomg.test.annotation.IntegrationTest;

@IntegrationTest
@SpringBootTest(classes = TestApplication.class)
@DisplayName("SettingRepository - findOne")
class ITSettingRepositoryFindOne {

    @Autowired
    private SettingRepository repository;

    @Test
    @DisplayName("When reading a float setting, then it is returned")
    @FloatSetting
    void testFindOne_Float() {
        final Optional<Setting> setting;

        // WHEN
        setting = repository.findOne(SettingConstants.CODE);

        // THEN
        Assertions.assertThat(setting)
            .as("When reading a float setting, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When reading a float setting, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit")
                .isEqualTo(Settings.floatValue()));
    }

    @Test
    @DisplayName("When reading a integer setting, then it is returned")
    @IntegerSetting
    void testFindOne_Integer() {
        final Optional<Setting> setting;

        // WHEN
        setting = repository.findOne(SettingConstants.CODE);

        // THEN
        Assertions.assertThat(setting)
            .as("When reading a integer setting, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When reading a integer setting, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit")
                .isEqualTo(Settings.intValue()));
    }

    @Test
    @DisplayName("When reading with no data, then nothing is returned")
    void testFindOne_NoData() {
        final Optional<Setting> setting;

        // WHEN
        setting = repository.findOne(SettingConstants.CODE);

        // THEN
        Assertions.assertThat(setting)
            .as("When reading with no data, then nothing is returned")
            .isEmpty();
    }

    @Test
    @DisplayName("When reading a string setting, then it is returned")
    @StringSetting
    void testFindOne_String() {
        final Optional<Setting> setting;

        // WHEN
        setting = repository.findOne(SettingConstants.CODE);

        // THEN
        Assertions.assertThat(setting)
            .as("When reading a string setting, then it is returned")
            .hasValueSatisfying(actual -> Assertions.assertThat(actual)
                .as("When reading a string setting, then it is returned")
                .usingRecursiveComparison()
                .ignoringFields("audit")
                .isEqualTo(Settings.stringValue()));
    }

}
