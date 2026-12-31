
package com.bernardomg.association.contacts.usecase.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.bernardomg.association.contacts.usecase.constants.AssociationSettingsKey;
import com.bernardomg.settings.domain.model.Setting;
import com.bernardomg.settings.domain.repository.SettingRepository;

import jakarta.transaction.Transactional;

@Transactional
public final class DefaultContactSettingsLoaderService implements ContactSettingsLoaderService {

    private final SettingRepository settingRepository;

    public DefaultContactSettingsLoaderService(final SettingRepository settingRepo) {
        super();

        settingRepository = settingRepo;
    }

    @Override
    public final void load() {
        final Collection<String> codes;
        Collection<Setting>      settings;
        Setting                  setting;

        // TODO: is this really needed?
        codes = List.of(AssociationSettingsKey.EMAIL, AssociationSettingsKey.GOOGLE_MAPS,
            AssociationSettingsKey.INSTAGRAM, AssociationSettingsKey.TEAMUP, AssociationSettingsKey.TELEGRAM);
        for (final String code : codes) {
            settings = new ArrayList<>();
            if (!settingRepository.exists(code)) {
                setting = new Setting("string", code, "");
                settings.add(setting);
            }
            settingRepository.saveAll(settings);
        }
    }

}
