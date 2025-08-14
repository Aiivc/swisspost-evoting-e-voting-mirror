/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { DebugElement } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { MockStore } from '@ngrx/store/testing';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { UiComponentsModule } from '@vp/voter-portal-ui-components';
import { ProcessCancellationService } from '@vp/voter-portal-ui-services';
import { MockComponent, MockModule, MockProvider } from 'ng-mocks';
import { TranslateTestingModule } from 'ngx-translate-testing';
import { ConfirmComponent } from './confirm.component';
import { MockStoreProvider, setState } from '@vp/shared-util-testing';
import { ConfirmActions } from '@vp/voter-portal-ui-state';
import { IconComponent } from "@vp/shared-ui-components";

class MockState {
	voteCastReturnCode = '12345678';
	cast = false;
}

describe('ConfirmComponent', () => {
	let fixture: ComponentFixture<ConfirmComponent>;
	let store: MockStore;
	const initialState = Object.freeze(new MockState());
	let cancelProcessService: ProcessCancellationService;
	let faqService: FAQService;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [ConfirmComponent],
			imports: [
				TranslateTestingModule.withTranslations({}),
				MockModule(UiComponentsModule),
				MockComponent(IconComponent)
			],
			providers: [
				MockStoreProvider(initialState),
				MockProvider(ProcessCancellationService),
				MockProvider(FAQService),
			],
		}).compileComponents();
	});

	beforeEach(() => {
		store = TestBed.inject(MockStore);
		cancelProcessService = TestBed.inject(ProcessCancellationService);
		faqService = TestBed.inject(FAQService);
		fixture = TestBed.createComponent(ConfirmComponent);
		fixture.detectChanges();
	});

	describe('confirm-code', () => {
		it('should show cast vote return code formatted correctly', () => {
			const crvtElement = fixture.debugElement.query(
				By.css('#cvrt'),
			).nativeElement;
			expect(crvtElement.textContent).toContain('1234 5678');
		});
	});

	describe('messages "vote casted"', () => {
		let messageDiv: DebugElement;

		const setCastFlag = (flag: boolean) => {
			setState(store, { ...initialState, cast: flag });
			fixture.detectChanges();
			messageDiv = fixture.debugElement.query(By.css('#message-vote-casted'));
		};

		it('should not show message "confirm.main.votecasted" if user did not cast vote in previous session', () => {
			setCastFlag(false);
			expect(messageDiv).toBeNull();
		});

		it('should show message "confirm.main.votecasted" if user did cast vote in previous session', () => {
			setCastFlag(true);
			expect(messageDiv.nativeElement.textContent).toContain(
				'confirm.main.votecasted',
			);
		});
	});

	describe('quit button', () => {
		it('should call quit on click on quit-button', () => {
			jest.spyOn(store, 'dispatch');

			const quitButtonElement = fixture.debugElement.query(
				By.css('#quit-button'),
			).nativeElement;

			quitButtonElement.click();

			expect(store.dispatch).toHaveBeenCalledWith(ConfirmActions.endClicked());
		});
	});
});
