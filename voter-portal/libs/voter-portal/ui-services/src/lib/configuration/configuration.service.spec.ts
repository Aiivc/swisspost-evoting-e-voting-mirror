/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { MockProvider } from 'ng-mocks';
import {
    InterpolatableTranslationObject,
    TranslateService,
    TranslateStore,
} from '@ngx-translate/core';
import {
    MockStoreProvider,
    RandomBetween,
    RandomElectionEventId,
    RandomInt,
    RandomString,
    setState,
} from '@vp/shared-util-testing';
import { ExtendedAuthenticationFactorType, VoterPortalConfig } from '@vp/voter-portal-util-types';
import { MockStore } from '@ngrx/store/testing';
import { of } from 'rxjs';

import { ConfigurationService } from './configuration.service';
import { describe } from 'node:test';

describe('ConfigurationService', () => {
    let service: ConfigurationService;
    let store: MockStore;
    let translate: TranslateService;
    let translateStore: TranslateStore;
    let mockConfig: VoterPortalConfig;

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [
                MockStoreProvider(),
                MockProvider(TranslateService),
                MockProvider(TranslateStore),
            ],
        });
        service = TestBed.inject(ConfigurationService);
        store = TestBed.inject(MockStore);
        translate = TestBed.inject(TranslateService);
        translateStore = TestBed.inject(TranslateStore);

        mockConfig = {
            electionEventId: RandomElectionEventId(),
            extendedAuthenticationFactorType: RandomBetween(
                ExtendedAuthenticationFactorType.BirthDate,
                ExtendedAuthenticationFactorType.BirthYear,
            ),
            contestsCapabilities: { writeIns: RandomBetween(true, false) },
            requestTimeout: {
                authenticateVoter: RandomInt(),
                sendVote: RandomInt(),
                confirmVote: RandomInt(),
            },
            header: {
                logo: RandomString(),
                logoHeight: {
                    desktop: RandomInt(),
                    mobile: RandomInt(),
                },
            },
            translatePlaceholders: {
                placeholder: {
                    DE: RandomString(),
                    FR: RandomString(),
                    IT: RandomString(),
                    RM: RandomString(),
                },
            },
            favicon: RandomString(),
        };
    });

    function getTranslations(lang: string): Record<string, InterpolatableTranslationObject> {
        return {
            [lang]: { 'translation.key': RandomString() },
        };
    }

    it('should be created', () => {
        expect(service).toBeTruthy();
    });

    it('should initialize properties from store configuration', () => {
        setState(store, { config: mockConfig });

        Object.entries(mockConfig).forEach(([key, value]) => {
            expect(service[key as keyof VoterPortalConfig]).toEqual(value);
        });
    });

    describe('translation placeholders', () => {
        let lang: string;

        beforeEach(() => {
            lang = 'en';

            // Mock the methods used by ConfigurationService
            jest.spyOn(translate, 'getCurrentLang').mockReturnValue(lang);
            jest.spyOn(translateStore, 'hasTranslationFor').mockReturnValue(true);
            jest.spyOn(translate, 'reloadLang').mockReturnValue(of({}));
        });

        it('should reload translations when store configuration is received and translation exists', () => {
            setState(store, { config: mockConfig });

            expect(translate.getCurrentLang).toHaveBeenCalled();
            expect(translateStore.hasTranslationFor).toHaveBeenCalledWith(lang);
            expect(translate.reloadLang).toHaveBeenCalledWith(lang);
        });

        it('should not reload translations if no current language is set', () => {
            jest.spyOn(translate, 'getCurrentLang').mockReturnValue(null as any);
            setState(store, { config: mockConfig });

            expect(translate.reloadLang).not.toHaveBeenCalled();
        });

        it('should not reload translations if translation does not exist for current language', () => {
            jest.spyOn(translateStore, 'hasTranslationFor').mockReturnValue(false);
            setState(store, { config: mockConfig });

            expect(translate.reloadLang).not.toHaveBeenCalled();
        });
    });
});
