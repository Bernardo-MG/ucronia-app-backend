
package com.bernardomg.association.sponsor.test.service.unit;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.profile.domain.repository.ContactMethodRepository;
import com.bernardomg.association.profile.test.configuration.factory.ProfileConstants;
import com.bernardomg.association.sponsor.domain.exception.MissingSponsorException;
import com.bernardomg.association.sponsor.domain.model.Sponsor;
import com.bernardomg.association.sponsor.domain.repository.SponsorRepository;
import com.bernardomg.association.sponsor.test.configuration.factory.Sponsors;
import com.bernardomg.association.sponsor.usecase.service.DefaultSponsorService;
import com.bernardomg.validation.domain.model.FieldFailure;
import com.bernardomg.validation.test.assertion.ValidationAssertions;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultSponsorService - patch")
class TestSponsorServicePatch {

    @Mock
    private ContactMethodRepository contactMethodRepository;

    @InjectMocks
    private DefaultSponsorService   service;

    @Mock
    private SponsorRepository       sponsorRepository;

    @Test
    @DisplayName("When there is an sponsor with an existing identifier, then an exception is thrown")
    void testPatch_IdentifierExists() {
        final ThrowingCallable action;
        final Sponsor          sponsor;

        // GIVEN
        sponsor = Sponsors.valid();

        given(sponsorRepository.findOne(ProfileConstants.NUMBER)).willReturn(Optional.of(sponsor));
        given(sponsorRepository.existsByIdentifierForAnother(ProfileConstants.NUMBER, ProfileConstants.IDENTIFIER))
            .willReturn(true);

        // WHEN
        action = () -> service.patch(sponsor);

        // THEN
        ValidationAssertions.assertThatFieldFails(action,
            new FieldFailure("existing", "identifier", ProfileConstants.IDENTIFIER));
    }

    @Test
    @DisplayName("When there is a nonexistent sponsor, then an exception is thrown")
    void testPatch_NotExisting_Exception() {
        final Sponsor          sponsor;
        final ThrowingCallable action;

        // GIVEN
        sponsor = Sponsors.nameChange();

        given(sponsorRepository.findOne(ProfileConstants.NUMBER)).willReturn(Optional.empty());

        // WHEN
        action = () -> service.patch(sponsor);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("When there is a nonexistent sponsor, then an exception is thrown")
            .isInstanceOf(MissingSponsorException.class);
    }

    @Test
    @DisplayName("When patching the name, then the change is persisted")
    void testPatch_OnlyName_PersistedData() {
        final Sponsor sponsor;

        // GIVEN
        sponsor = Sponsors.nameChangePatch();

        given(sponsorRepository.findOne(ProfileConstants.NUMBER)).willReturn(Optional.of(Sponsors.valid()));

        // WHEN
        service.patch(sponsor);

        // THEN
        verify(sponsorRepository).save(Sponsors.nameChange());
    }

    @Test
    @DisplayName("When there is a sponsor having padding whitespaces in first and last name, then these whitespaces are removed")
    void testPatch_Padded_PersistedData() {
        final Sponsor sponsor;

        // GIVEN
        sponsor = Sponsors.padded();

        given(sponsorRepository.findOne(ProfileConstants.NUMBER)).willReturn(Optional.of(Sponsors.valid()));

        // WHEN
        service.patch(sponsor);

        // THEN
        verify(sponsorRepository).save(Sponsors.valid());
    }

    @Test
    @DisplayName("When updating a sponsor, then the change is persisted")
    void testPatch_PersistedData() {
        final Sponsor sponsor;

        // GIVEN
        sponsor = Sponsors.nameChange();

        given(sponsorRepository.findOne(ProfileConstants.NUMBER)).willReturn(Optional.of(Sponsors.valid()));

        // WHEN
        service.patch(sponsor);

        // THEN
        verify(sponsorRepository).save(Sponsors.nameChange());
    }

    @Test
    @DisplayName("When updating a sponsor, then the change is returned")
    void testPatch_ReturnedData() {
        final Sponsor sponsor;
        final Sponsor updated;

        // GIVEN
        sponsor = Sponsors.nameChange();

        given(sponsorRepository.findOne(ProfileConstants.NUMBER)).willReturn(Optional.of(Sponsors.valid()));
        given(sponsorRepository.save(Sponsors.nameChange())).willReturn(Sponsors.nameChange());

        // WHEN
        updated = service.patch(sponsor);

        // THEN
        Assertions.assertThat(updated)
            .as("When updating a sponsor, then the change is returned")
            .isEqualTo(Sponsors.nameChange());
    }

}
