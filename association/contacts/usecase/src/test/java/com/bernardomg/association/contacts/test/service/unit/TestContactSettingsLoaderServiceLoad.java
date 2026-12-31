
package com.bernardomg.association.contacts.test.service.unit;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

import java.util.Collection;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.contacts.usecase.constants.AssociationSettingsKey;
import com.bernardomg.association.contacts.usecase.service.DefaultContactSettingsLoaderService;
import com.bernardomg.settings.domain.model.Setting;
import com.bernardomg.settings.domain.repository.SettingRepository;
import com.bernardomg.settings.test.factory.SettingConstants;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultContactSettingsLoaderService - load")
class TestContactSettingsLoaderServiceLoad {

    @InjectMocks
    private DefaultContactSettingsLoaderService service;

    @Mock
    private SettingRepository                   settingRepository;

    @Captor
    private ArgumentCaptor<Collection<Setting>> settingsCaptor;

    @Test
    @DisplayName("When all contact settings exist, then none are replaced")
    void testLoad_Existing() {
        // GIVEN
        given(settingRepository.exists(anyString())).willReturn(true);

        // WHEN
        service.load();

        // THEN
        verify(settingRepository, atLeastOnce()).saveAll(settingsCaptor.capture());

        Assertions.assertThat(settingsCaptor.getAllValues())
            .as("No existing contact settings are replaced")
            .flatExtracting(settings -> settings)
            .isEmpty();
    }

    @Test
    @DisplayName("When all contact settings are missing, then they are created with empty values")
    void testLoad_Missing() {
        // GIVEN
        given(settingRepository.exists(anyString())).willReturn(false);

        // WHEN
        service.load();

        // THEN
        verify(settingRepository, atLeastOnce()).saveAll(settingsCaptor.capture());

        Assertions.assertThat(settingsCaptor.getAllValues())
            .as("All missing contact settings are created with empty values")
            .flatExtracting(settings -> settings)
            .containsExactlyInAnyOrder(new Setting(SettingConstants.STRING_TYPE, AssociationSettingsKey.EMAIL, ""),
                new Setting(SettingConstants.STRING_TYPE, AssociationSettingsKey.GOOGLE_MAPS, ""),
                new Setting(SettingConstants.STRING_TYPE, AssociationSettingsKey.INSTAGRAM, ""),
                new Setting(SettingConstants.STRING_TYPE, AssociationSettingsKey.TEAMUP, ""),
                new Setting(SettingConstants.STRING_TYPE, AssociationSettingsKey.TELEGRAM, ""));
    }

    @Test
    @DisplayName("When only the email setting exists, then only missing contact settings are created")
    void testLoad_PartiallyExisting() {
        // GIVEN
        given(settingRepository.exists(AssociationSettingsKey.EMAIL)).willReturn(true);

        // WHEN
        service.load();

        // THEN
        verify(settingRepository, atLeastOnce()).saveAll(settingsCaptor.capture());

        Assertions.assertThat(settingsCaptor.getAllValues())
            .as("Only missing contact settings are created")
            .flatExtracting(settings -> settings)
            .containsExactlyInAnyOrder(
                new Setting(SettingConstants.STRING_TYPE, AssociationSettingsKey.GOOGLE_MAPS, ""),
                new Setting(SettingConstants.STRING_TYPE, AssociationSettingsKey.INSTAGRAM, ""),
                new Setting(SettingConstants.STRING_TYPE, AssociationSettingsKey.TEAMUP, ""),
                new Setting(SettingConstants.STRING_TYPE, AssociationSettingsKey.TELEGRAM, ""));
    }

}
