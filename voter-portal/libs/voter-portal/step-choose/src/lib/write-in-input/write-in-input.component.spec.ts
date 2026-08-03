/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormControl } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { provideMockStore } from '@ngrx/store/testing';
import {
	MockElectionInformation,
	MockTranslateServiceProvider,
} from '@vp/shared-util-testing';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { FAQSection } from '@vp/voter-portal-util-types';
import { MockProvider } from 'ng-mocks';
import { WriteInInputComponent } from './write-in-input.component';

describe('WriteInInputComponent', () => {
	let component: WriteInInputComponent;
	let fixture: ComponentFixture<WriteInInputComponent>;
	let faqService: FAQService;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [WriteInInputComponent],
			providers: [
				provideMockStore({
					initialState: {
						sharedState: {
							writeInAlphabet: ' abcdefghijklmnopqrstuvwxyz',
						},
					},
				}),
				MockProvider(FAQService, { showFAQ: jest.fn() }),
				MockTranslateServiceProvider({}),
			],
		}).compileComponents();
	});

	function createComponent({
		allowedWriteIns,
		implicitWriteInCandidates = [],
		showErrors = false,
	}: {
		allowedWriteIns?: Set<string>;
		implicitWriteInCandidates?: string[];
		showErrors?: boolean;
	} = {}) {
		fixture = TestBed.createComponent(WriteInInputComponent);
		component = fixture.componentInstance;
		faqService = TestBed.inject(FAQService);

		const electionInformation = MockElectionInformation({
			writeInsAllowed: true,
		});
		electionInformation.implicitWriteInCandidates = implicitWriteInCandidates;

		fixture.componentRef.setInput('electionInformation', electionInformation);
		fixture.componentRef.setInput('allowedWriteIns', allowedWriteIns);
		fixture.componentRef.setInput('showErrors', showErrors);
		fixture.componentRef.setInput('isAtMandateLimit', false);
		fixture.componentRef.setInput('inputId', 'write-in-input');
		fixture.componentRef.setInput('ariaLabel', 'Write-in input');
		fixture.detectChanges();
	}

	function setRenderedValue(value: string) {
		const input: HTMLInputElement = fixture.debugElement.query(
			By.css('input'),
		).nativeElement;

		input.value = value;
		input.dispatchEvent(new Event('input'));
		fixture.detectChanges();
	}

	it('should create', () => {
		createComponent();

		expect(component).toBeTruthy();
	});

	it('should write a value without emitting a change event', () => {
		createComponent();
		const onChange = jest.fn();

		component.registerOnChange(onChange);
		component.writeValue('john doe');

		expect(component.writeInFormControl.value).toBe('john doe');
		expect(onChange).not.toHaveBeenCalled();
	});

	it('should normalize the input value and propagate changes', () => {
		createComponent();
		const onChange = jest.fn();

		component.registerOnChange(onChange);
		component.onInput('  john    doe   ');

		expect(component.writeInFormControl.value).toBe('john doe');
		expect(onChange).toHaveBeenCalledWith('john doe');
	});

	it('should notify when the input is blurred', () => {
		createComponent();
		const onTouched = jest.fn();

		component.registerOnTouched(onTouched);
		component.onBlur();

		expect(onTouched).toHaveBeenCalledTimes(1);
	});

	it('should toggle the disabled state of the form control', () => {
		createComponent();

		component.setDisabledState(true);
		expect(component.writeInFormControl.disabled).toBe(true);

		component.setDisabledState(false);
		expect(component.writeInFormControl.disabled).toBe(false);
	});

	it('should focus the rendered input', () => {
		createComponent();
		const input = fixture.debugElement.query(By.css('input')).nativeElement;
		const focusSpy = jest.spyOn(input, 'focus');

		component.focus();

		expect(focusSpy).toHaveBeenCalledTimes(1);
	});

	it('should prevent form submission on enter', () => {
		createComponent();

		expect(component.preventFormSubmission()).toBe(false);
	});

	it('should report incorrect format validation errors', () => {
		createComponent();

		component.writeInFormControl.setValue('johndoe');
		component.writeInFormControl.updateValueAndValidity();

		expect(component.validate(new FormControl(''))).toEqual(
			expect.objectContaining({ incorrectFormat: true }),
		);
	});

	it('should report incorrect character validation errors', () => {
		createComponent();

		component.writeInFormControl.setValue('john doe!');
		component.writeInFormControl.updateValueAndValidity();

		expect(component.validate(new FormControl(''))).toEqual(
			expect.objectContaining({ incorrectCharacters: true }),
		);
	});

	it('should reject write-ins that were not selected in the primary election', () => {
		createComponent({ allowedWriteIns: new Set(['john roe']) });

		component.writeInFormControl.setValue('john doe');
		component.writeInFormControl.updateValueAndValidity();

		expect(component.validate(new FormControl(''))).toEqual(
			expect.objectContaining({ notSelectedInPrimary: true }),
		);
	});

	it('should accept implicit write-ins', () => {
		createComponent({
			allowedWriteIns: new Set(['john roe']),
			implicitWriteInCandidates: ['john doe'],
		});

		component.writeInFormControl.setValue('john doe');
		component.writeInFormControl.updateValueAndValidity();

		expect(component.validate(new FormControl(''))).toBeNull();
	});

	it('should notify when validators change', () => {
		createComponent();
		const onValidatorChange = jest.fn();

		component.registerOnValidatorChange(onValidatorChange);
		fixture.componentRef.setInput('allowedWriteIns', new Set(['john roe']));
		fixture.detectChanges();

		expect(onValidatorChange).toHaveBeenCalled();
	});

	it('should render the invalid format message', () => {
		createComponent({ showErrors: true });

		setRenderedValue('johndoe');

		const alert = fixture.debugElement.query(By.css('p.text-warning'));

		expect(alert.nativeElement.textContent).toContain(
			'listandcandidates.writein.invalidformat',
		);
		expect(alert.nativeElement.textContent).toContain(
			'listandcandidates.writein.invalidformat.seeinfo',
		);
	});

	it('should render the invalid characters message', () => {
		createComponent({ showErrors: true });

		setRenderedValue('john doe!');

		const alert = fixture.debugElement.query(By.css('p.text-warning'));

		expect(alert.nativeElement.textContent).toContain(
			'listandcandidates.writein.invalidcharacters',
		);
		expect(alert.nativeElement.textContent).toContain(
			'listandcandidates.writein.invalidcharacters.seevalidones',
		);
	});

	it('should render the primary-election message without implicit write-ins', () => {
		createComponent({
			allowedWriteIns: new Set(['john roe']),
			showErrors: true,
		});

		setRenderedValue('john doe');

		const alert = fixture.debugElement.query(By.css('p.text-warning'));

		expect(alert.nativeElement.textContent).toContain(
			'listandcandidates.writein.notinprimary',
		);
	});

	it('should render the implicit write-ins in the primary-election message', () => {
		createComponent({
			allowedWriteIns: new Set(['john roe']),
			implicitWriteInCandidates: ['john doe', 'jane roe'],
			showErrors: true,
		});

		setRenderedValue('jack black');

		const alert = fixture.debugElement.query(By.css('p.text-warning'));

		expect(alert.nativeElement.textContent).toContain(
			'listandcandidates.writein.notinprimaryandnotimplicit',
		);
		expect(alert.nativeElement.textContent).toContain('john doe, jane roe');
	});

	it('should delegate FAQ opening from the rendered error action', () => {
		createComponent({ showErrors: true });

		setRenderedValue('johndoe');

		fixture.debugElement.query(By.css('.btn-faq')).nativeElement.click();

		expect(faqService.showFAQ).toHaveBeenCalledWith(
			FAQSection.HowToUseWriteIns,
		);
	});

	it('should clear validators on destroy', () => {
		createComponent();

		component.ngOnDestroy();

		expect(component.writeInFormControl.validator).toBeNull();
	});
});
