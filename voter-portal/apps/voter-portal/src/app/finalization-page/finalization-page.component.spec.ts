/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {By} from "@angular/platform-browser";
import {MockStore} from "@ngrx/store/testing";
import {DebugElement} from "@angular/core";
import {IconComponent} from "@vp/shared-ui-components";
import {UiComponentsModule} from "@vp/voter-portal-ui-components";
import {TranslateTestingModule} from 'ngx-translate-testing';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {FinalizationPageComponent} from './finalization-page.component';
import {MockStoreProvider, setState} from "@vp/shared-util-testing";

describe('FinalizationPageComponent', () => {
	let component: FinalizationPageComponent;
	let fixture: ComponentFixture<FinalizationPageComponent>;
	let store: MockStore;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				UiComponentsModule,
				IconComponent,
				TranslateTestingModule.withTranslations({
					FR: {
						'finalization.clearbrowsercacherecommanded': 'Message with <strong>bold</strong> text.'
					}
				}).withDefaultLanguage('FR'),
			],
			declarations: [FinalizationPageComponent],
			providers: [
				MockStoreProvider(),
			]
		}).compileComponents();
	});

	beforeEach(() => {
		store = TestBed.inject(MockStore);
		fixture = TestBed.createComponent(FinalizationPageComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should correctly render the clear browser cache recommendation', () => {
		const strongText: HTMLElement = fixture.nativeElement.querySelector('#clearCache > strong');
		expect(strongText).toBeTruthy();
	});

	describe('messages "vote cast in previous session"', () => {
		let messageDiv: DebugElement;

		const setCastFlag = (flag: boolean) => {
			setState(store, { voteCastInPreviousSession: flag });
			fixture.detectChanges();
			messageDiv = fixture.debugElement.query(By.css('#message-vote-cast-in-previous-session'));
		};

		it('should not show message "confirm.main.votecastinprevioussession" if user did not cast vote in previous session', () => {
			setCastFlag(false);
			expect(messageDiv).toBeNull();
		});

		it('should show message "confirm.main.votecastinprevioussession" if user did cast vote in previous session', () => {
			setCastFlag(true);
			expect(messageDiv.nativeElement.textContent).toContain(
				'confirm.main.votecastinprevioussession',
			);
		});
	});
});
