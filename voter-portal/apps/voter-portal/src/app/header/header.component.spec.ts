/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, DebugElement } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By, Title } from '@angular/platform-browser';
import { provideRouter, Router, RouterLink, Routes } from '@angular/router';
import { NgbCollapseModule } from '@ng-bootstrap/ng-bootstrap';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    MockTranslateServiceProvider,
    RandomArray,
    RandomElectionEventId,
    RandomItem,
    setState,
} from '@vp/shared-util-testing';
import { environment } from '@vp/voter-portal-data-access';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { LanguageSelectorActions } from '@vp/voter-portal-ui-state';
import {
    ExtendedAuthenticationFactorType,
    Language,
    VoterPortalConfig,
    VotingRoutePath,
} from '@vp/voter-portal-util-types';
import { MockComponent, MockModule, MockProvider } from 'ng-mocks';

import { HeaderComponent } from './header.component';

@Component({ template: '' })
class StepStubComponent {}

const stepRoutes: Routes = [
    VotingRoutePath.LegalTerms,
    VotingRoutePath.StartVoting,
    VotingRoutePath.Choose,
    VotingRoutePath.Review,
    VotingRoutePath.Verify,
].map(path => ({ path, component: StepStubComponent }));

// Mock environment configuration
jest.mock('@vp/voter-portal-data-access');
environment.availableLanguages = RandomArray(
    i => {
        return { id: `lang-${i}`, label: `Language ${i}` };
    },
    6,
    3,
);

describe('HeaderComponent', () => {
    let fixture: ComponentFixture<HeaderComponent>;
    let voterPortalConfig: VoterPortalConfig;

    const defaultLanguage: Language = RandomItem(environment.availableLanguages);

    beforeEach(async () => {
        voterPortalConfig = {
            electionEventId: RandomElectionEventId(),
            extendedAuthenticationFactorType: ExtendedAuthenticationFactorType.BirthYear,
            contestsCapabilities: {
                writeIns: true,
            },
            requestTimeout: {
                authenticateVoter: 30000,
                sendVote: 120000,
                confirmVote: 120000,
            },
            header: {
                logo: '',
                logoHeight: { desktop: 0, mobile: 0 },
            },
            favicon: '',
        };
        await TestBed.configureTestingModule({
            imports: [
                TranslateModule,
                HeaderComponent,
                MockModule(NgbCollapseModule),
                MockComponent(IconComponent),
            ],
            providers: [
                provideRouter(stepRoutes),
                provideMockStore({ initialState: {} }),
                MockProvider(FAQService),
                MockProvider(Title),
                MockProvider(ConfigurationService, voterPortalConfig),
                MockTranslateServiceProvider({}, defaultLanguage.id),
            ],
        }).compileComponents();
    });

    beforeEach(() => {
        fixture = TestBed.createComponent(HeaderComponent);
        fixture.detectChanges();
    });

    describe('skip link', () => {
        let router: Router;

        beforeEach(() => {
            router = TestBed.inject(Router);
        });

        function getSkipLink(headerFixture: ComponentFixture<HeaderComponent>): HTMLAnchorElement {
            headerFixture.detectChanges();
            return headerFixture.debugElement.query(By.directive(RouterLink)).nativeElement;
        }

        it('should target the main content of the current step', async () => {
            await router.navigateByUrl(`/${VotingRoutePath.Choose}`);

            expect(getSkipLink(fixture).getAttribute('href')).toBe(
                `/${VotingRoutePath.Choose}#main`,
            );
        });

        it('should follow sequential navigations between steps', async () => {
            await router.navigateByUrl(`/${VotingRoutePath.LegalTerms}`);
            expect(getSkipLink(fixture).getAttribute('href')).toBe(
                `/${VotingRoutePath.LegalTerms}#main`,
            );

            await router.navigateByUrl(`/${VotingRoutePath.StartVoting}`);
            expect(getSkipLink(fixture).getAttribute('href')).toBe(
                `/${VotingRoutePath.StartVoting}#main`,
            );

            await router.navigateByUrl(`/${VotingRoutePath.Verify}`);
            expect(getSkipLink(fixture).getAttribute('href')).toBe(
                `/${VotingRoutePath.Verify}#main`,
            );
        });

        it('should navigate to the main content of the current step when activated', async () => {
            await router.navigateByUrl(`/${VotingRoutePath.LegalTerms}`);
            await router.navigateByUrl(`/${VotingRoutePath.Review}`);

            getSkipLink(fixture).click();
            await fixture.whenStable();

            expect(router.url).toBe(`/${VotingRoutePath.Review}#main`);
        });

        it('should not repeat the fragment after the skip link was used', async () => {
            await router.navigateByUrl(`/${VotingRoutePath.Choose}#main`);
            expect(getSkipLink(fixture).getAttribute('href')).toBe(
                `/${VotingRoutePath.Choose}#main`,
            );

            await router.navigateByUrl(`/${VotingRoutePath.Review}`);
            expect(getSkipLink(fixture).getAttribute('href')).toBe(
                `/${VotingRoutePath.Review}#main`,
            );
        });

        it('should target the current step when the header is created after the navigation', async () => {
            await router.navigateByUrl(`/${VotingRoutePath.Choose}`);

            const recreatedFixture = TestBed.createComponent(HeaderComponent);

            expect(getSkipLink(recreatedFixture).getAttribute('href')).toBe(
                `/${VotingRoutePath.Choose}#main`,
            );
        });
    });

    describe('help', () => {
        let faqService: FAQService;

        beforeEach(() => {
            faqService = TestBed.inject(FAQService);
        });

        it('should open the FAQ with no specific section opened when the help button is clicked', () => {
            const showFAQSpy = jest.spyOn(faqService, 'showFAQ');
            const helpButton: HTMLButtonElement = fixture.debugElement.query(
                By.css('#mainHelpButton'),
            ).nativeElement;

            helpButton.click();

            expect(showFAQSpy).toHaveBeenNthCalledWith(1 /*, called without any arguments*/);
        });
    });

    describe('languages', () => {
        let store: MockStore;
        let translate: TranslateService;
        let languageOptions: DebugElement[];
        let newLanguage: Language;

        beforeEach(() => {
            store = TestBed.inject(MockStore);
            translate = TestBed.inject(TranslateService);

            languageOptions = fixture.debugElement.queryAll(By.css('#languageSelector > li'));

            newLanguage = RandomItem(environment.availableLanguages, language => {
                return language.id !== defaultLanguage.id;
            });
        });

        function setConfigLanguage(language?: Language) {
            if (language?.id) setState(store, { currentLanguage: language.id as string });
        }

        it('should show as all languages configured in the environment', () => {
            expect(languageOptions.length).toBe(environment.availableLanguages.length);
            environment.availableLanguages.forEach((language, i) => {
                expect(languageOptions[i].nativeElement.textContent).toContain(language.label);
            });
        });

        it('should show the default language as active if there is no language in the current config', () => {
            setConfigLanguage(undefined);

            fixture.detectChanges();

            const activeLanguage = fixture.debugElement.query(By.css('#languageSelector .active'));
            expect(activeLanguage.nativeElement.textContent).toContain(defaultLanguage.label);
        });

        it('should show the language from the config as active if there is one', () => {
            setConfigLanguage(newLanguage);

            fixture.detectChanges();

            const activeLanguage = fixture.debugElement.query(By.css('#languageSelector .active'));
            expect(activeLanguage.nativeElement.textContent).toContain(newLanguage.label);
        });

        describe('language change', () => {
            let newLanguageButton: HTMLButtonElement;

            beforeEach(() => {
                const newLanguageIndex = environment.availableLanguages.findIndex(language => {
                    return language.id === newLanguage.id;
                });

                newLanguageButton = languageOptions[newLanguageIndex].query(
                    By.css('button'),
                ).nativeElement;
            });

            it('should dispatch a language change action to the store', () => {
                const dispatchSpy = jest.spyOn(store, 'dispatch');

                newLanguageButton.click();

                expect(dispatchSpy).toHaveBeenNthCalledWith(
                    1,
                    LanguageSelectorActions.languageSelected({ lang: newLanguage.id }),
                );
            });

            it('should display the selected language as active', () => {
                setConfigLanguage(newLanguage);

                fixture.detectChanges();

                expect(newLanguageButton.classList).toContain('active');
            });

            it('should update the language used by the translate service', () => {
                const translateUseSpy = jest.spyOn(translate, 'use');

                setConfigLanguage(newLanguage);

                expect(translateUseSpy).toHaveBeenNthCalledWith(1, newLanguage.id);
            });

            it('should update the document language with a lowercase language tag', () => {
                setConfigLanguage(newLanguage);

                expect(document.documentElement.lang).toBe(newLanguage.id.toLowerCase());
            });
        });
    });
});
