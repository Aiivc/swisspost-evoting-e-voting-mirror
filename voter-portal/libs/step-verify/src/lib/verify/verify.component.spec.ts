/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {VerifyComponent} from './verify.component';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {ProcessCancellationService} from '@vp/ui-services';
import {MockComponent, MockModule, MockPipe, MockProvider} from 'ng-mocks';
import {VerifyVoteComponent} from '../verify-vote/verify-vote.component';
import {VerifyElectionGroupComponent} from '../verify-election-group/verify-election-group.component';
import {ConcatPipe, SortByPipe} from '@vp/ui-pipes';
import {mockConcat, mockSortBy, MockStoreProvider, setState,} from '@vp/util-testing';
import {UiComponentsModule} from '@vp/ui-components';
import {UiDirectivesModule} from '@vp/ui-directives';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {ReactiveFormsModule} from '@angular/forms';
import {VerifyActions} from '@vp/ui-state';
import {FAQSection} from '@vp/util-types';
import {MockStore} from '@ngrx/store/testing';
import {FAQService} from '@vp/feature-faq';
import {TranslateTestingModule} from 'ngx-translate-testing';
import {provideNgxMask} from 'ngx-mask';

describe('VerifyComponent', () => {
	let component: VerifyComponent;
	let fixture: ComponentFixture<VerifyComponent>;
	let faqService: FAQService;
	let store: MockStore;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				VerifyComponent,
				MockComponent(VerifyVoteComponent),
				MockComponent(VerifyElectionGroupComponent),
				MockPipe(SortByPipe, mockSortBy),
				MockPipe(ConcatPipe, mockConcat),
			],
			imports: [
				ReactiveFormsModule,
				MockModule(UiComponentsModule),
				MockModule(UiDirectivesModule),
				TranslateTestingModule.withTranslations({}),
			],
			providers: [
				MockStoreProvider(),
				MockProvider(FAQService),
				MockProvider(ProcessCancellationService),
				provideNgxMask(),
			],
		}).compileComponents();

		store = TestBed.inject(MockStore);
		faqService = TestBed.inject(FAQService);
		fixture = TestBed.createComponent(VerifyComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	describe('"abandonned process in previous session" message', () => {
		let sentButNotCastDiv: DebugElement;

		const setFlagSentButNotCast = (flag: boolean) => {
			setState(store, {sentButNotCast: flag});
			fixture.detectChanges();

			sentButNotCastDiv = fixture.debugElement.query(
				By.css('#warningSentButNotCast'),
			);
		};

		it('show "abandonned process in previous session" message if flag is set', () => {
			setFlagSentButNotCast(true);
			expect(sentButNotCastDiv.nativeElement.textContent).toContain(
				'verify.warning.abandonedprocess',
			);
		});

		it('do not show "abandonned process in previous session" message if flag is not set', () => {
			setFlagSentButNotCast(false);
			expect(sentButNotCastDiv).toBeFalsy();
		});
	});

	describe('form validation', () => {
		beforeEach(() => {
			fixture.detectChanges();
		});

		describe('initialState', () => {
			it('should not show validation error without clicking submit button', () => {
				const validationError = fixture.debugElement.query(
					By.css('#confirmation-key-required'),
				);
				expect(validationError).toBeFalsy();
			});
		});

		describe('validators', () => {
			const setInputValue = (value: string) => {
				const confirmationKeyInputElement = fixture.debugElement.query(
					By.css('#confirmationKey'),
				).nativeElement;
				confirmationKeyInputElement.value = value;
				confirmationKeyInputElement.dispatchEvent(new Event('input'));
				fixture.detectChanges();
			};

			it('should not validate with partial input', () => {
				setInputValue('1234');
				expect(
					fixture.debugElement.componentInstance.confirmationKey.invalid,
				).toBeTruthy();
			});

			it('should validate with valid input', () => {
				setInputValue('123456789');
				expect(
					fixture.debugElement.componentInstance.confirmationKey.invalid,
				).toBeFalsy();
			});
		});

		describe('validation error messages', () => {
			let validationErrorDiv: DebugElement;

			const setConfirmationKeyAndClickSubmit = (confirmationKey: string) => {
				fixture.debugElement.componentInstance.confirmationKey.setValue(
					confirmationKey,
				);
				fixture.detectChanges();

				const confirmButtonElement = fixture.debugElement.query(
					By.css('#btn_confirm_vote'),
				).nativeElement;

				confirmButtonElement.click();
				fixture.detectChanges();

				validationErrorDiv = fixture.debugElement.query(
					By.css('#confirmation-key-required'),
				);
			};

			it('should show validation error without input after submit button is clicked', () => {
				setConfirmationKeyAndClickSubmit('');
				expect(validationErrorDiv).toBeTruthy();
			});

			it('should not show validation error with correct input after submit button is clicked', () => {
				setConfirmationKeyAndClickSubmit('123456789');
				expect(validationErrorDiv).toBeFalsy();
			});
		});

		describe('check call to dispatch store action', () => {
			const castVoteWithKey = (value: string) => {
				fixture.debugElement.componentInstance.confirmationKey.setValue(value);
				fixture.detectChanges();
				fixture.debugElement.componentInstance.cast();
			};

			beforeEach(() => {
				jest.spyOn(store, 'dispatch');
			});

			it('should call dispatch action if input was valid', () => {
				const mockConfirmationKey = '123456789';
				castVoteWithKey(mockConfirmationKey);
				expect(store.dispatch).toHaveBeenCalledWith(
					VerifyActions.castVoteClicked({
						confirmationKey: mockConfirmationKey,
					}),
				);
			});

			it('should not call dispatch action if input was not valid', () => {
				castVoteWithKey('');
				expect(store.dispatch).not.toHaveBeenCalled();
			});
		});
	});
	describe('disable submit button while loading', () => {
		let confirmButton: DebugElement;
		const setLoadingState = (isLoading: boolean) => {
			setState(store, {loading: isLoading});
			fixture.detectChanges();

			confirmButton = fixture.debugElement.query(By.css('#btn_confirm_vote'));
		};

		it('should not disable button while not loading data', () => {
			setLoadingState(false);
			expect(confirmButton.nativeElement.disabled).toBeFalsy();
		});

		it('should disable button while loading data', () => {
			setLoadingState(true);
			expect(confirmButton.nativeElement.disabled).toBeTruthy();
		});
	});

	describe('help buttons', () => {
		const clickHelpButton = (helpButtonId: string) => {
			jest.spyOn(faqService, 'showFAQ');
			const faqButton = fixture.debugElement.query(By.css(`#${helpButtonId}`));
			faqButton.nativeElement.click();
		};

		it('should call showFAQ on click on show-faq-choice-codes-link', () => {
			clickHelpButton('show-faq-choice-codes-link');
			expect(faqService.showFAQ).toBeCalledWith(
				FAQSection.WhatAreChoiceReturnCodes,
			);
		});

		it('should call showFAQ on click on show-faq-codes-do-not-match-link', () => {
			clickHelpButton('show-faq-codes-do-not-match-link');
			expect(faqService.showFAQ).toBeCalledWith(
				FAQSection.WhatIfCodesDoNotMatch,
			);
		});

		it('should call showFAQ on click on show-faq-whatis-confirmationkey-link', () => {
			clickHelpButton('show-faq-whatis-confirmationkey-link');
			expect(faqService.showFAQ).toBeCalledWith(
				FAQSection.WhatIsConfirmationKey,
			);
		});
	});
});
