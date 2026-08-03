/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { SimpleChange } from '@angular/core';
import {
	ComponentFixture,
	TestBed,
	fakeAsync,
	flushMicrotasks,
	tick,
} from '@angular/core/testing';
import { FormControl } from '@angular/forms';
import { provideMockStore } from '@ngrx/store/testing';
import {
	MockElectionInformation,
	MockTranslateServiceProvider,
} from '@vp/shared-util-testing';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { MockProvider } from 'ng-mocks';
import { ChooseElectionWriteInComponent } from './choose-election-write-in.component';

describe('ChooseElectionWriteInComponent', () => {
	let component: ChooseElectionWriteInComponent;
	let fixture: ComponentFixture<ChooseElectionWriteInComponent>;
	let faqService: FAQService;
	let writeInControl: FormControl<string | null>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [ChooseElectionWriteInComponent],
			providers: [
				provideMockStore({
					initialState: {
						sharedState: {
							writeInAlphabet: ' abcdefghijklmnopqrstuvwxyz',
							hasSubmittedAnswer: false,
						},
					},
				}),
				MockProvider(FAQService, { showFAQ: jest.fn() }),
				MockTranslateServiceProvider({}),
			],
		}).compileComponents();
	});

	beforeEach(() => {
		fixture = TestBed.createComponent(ChooseElectionWriteInComponent);
		component = fixture.componentInstance;
		faqService = TestBed.inject(FAQService);
		writeInControl = new FormControl<string | null>('John Doe');

		const electionInformation = MockElectionInformation({
			writeInsAllowed: true,
		});
		electionInformation.implicitWriteInCandidates = [];
		fixture.componentRef.setInput('electionInformation', electionInformation);
		fixture.componentRef.setInput('positionOnList', 1);
		fixture.componentRef.setInput('writeInControl', writeInControl);
		fixture.componentRef.setInput('allowedWriteIns', undefined);
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should normalize write-in input values', () => {
		component.setWriteIn('  Jane    Doe   ');
		expect(writeInControl.value).toBe('Jane Doe');
	});

	it('should delegate FAQ opening', () => {
		component.showWriteInsFAQ();
		expect(faqService.showFAQ).toHaveBeenCalled();
	});

	it('should prevent form submission', () => {
		expect(component.preventFormSubmission()).toBe(false);
	});

	it('should add allowed write-in validator on allowedWriteIns changes', () => {
		fixture.componentRef.setInput('allowedWriteIns', new Set(['John Doe']));
		component.ngOnChanges({
			allowedWriteIns: new SimpleChange(
				undefined,
				new Set(['John Doe']),
				false,
			),
		});
		writeInControl.setValue('Someone Else');
		writeInControl.updateValueAndValidity();

		expect(writeInControl.errors?.['notSelectedInPrimary']).toBe(true);
	});

	it('should initialize validators and focus input after content init', fakeAsync(() => {
		writeInControl.setValue('John Doe');

		component.ngAfterContentInit();
		flushMicrotasks();
		tick();

		expect(component.initialWriteIn).toBe('John Doe');
		expect(writeInControl.validator).toBeTruthy();
	}));

	it('should clear validators on destroy', fakeAsync(() => {
		component.ngOnDestroy();
		tick();

		expect(writeInControl.validator).toBeNull();
	}));
});
