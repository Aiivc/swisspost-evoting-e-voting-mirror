/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideMockStore } from '@ngrx/store/testing';
import { MockElectionInformation, MockTranslateServiceProvider } from '@vp/shared-util-testing';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { FAQSection } from '@vp/voter-portal-util-types';
import { MockProvider } from 'ng-mocks';
import { WriteInInputComponent } from './write-in-input.component';

describe('WriteInInputComponent', () => {
    let component: WriteInInputComponent;
    let fixture: ComponentFixture<WriteInInputComponent>;
    let faqService: FAQService;
    let electionIdentification: string;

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
    }: {
        allowedWriteIns?: Set<string>;
        implicitWriteInCandidates?: string[];
    } = {}) {
        fixture = TestBed.createComponent(WriteInInputComponent);
        component = fixture.componentInstance;
        faqService = TestBed.inject(FAQService);

        const electionInformation = MockElectionInformation({
            writeInsAllowed: true,
        });
        electionInformation.implicitWriteInCandidates = implicitWriteInCandidates;
        electionIdentification = electionInformation.election.electionIdentification;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('allowedWriteIns', allowedWriteIns);
        fixture.componentRef.setInput('isAtMandateLimit', false);
        fixture.detectChanges();
    }

    function setRenderedValue(value: string) {
        const input: HTMLInputElement = fixture.debugElement.query(By.css('input')).nativeElement;

        input.value = value;
        input.dispatchEvent(new Event('input'));
        fixture.detectChanges();
    }

    it('should create', () => {
        createComponent();

        expect(component).toBeTruthy();
    });

    it('should prefill the write-in value', () => {
        createComponent();

        component.setValue('  john   doe  ');

        expect(component.formControl.value).toBe('  john   doe  ');
    });

    it('should normalize the value on confirmation', () => {
        createComponent();
        const confirmed = jest.fn<void, [string]>();
        component.confirmed.subscribe(confirmed);

        component.formControl.setValue('  john   doe  ');
        component.confirm();

        expect(confirmed).toHaveBeenCalledWith('john doe');
        expect(component.formControl.value).toBe('');
    });

    it('should accept a value that is only valid once normalized', () => {
        createComponent();

        component.formControl.setValue('  john   doe  ');
        component.formControl.updateValueAndValidity();

        expect(component.formControl.errors).toBeNull();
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

    it('should expose the disabled confirmation description until a value is entered', () => {
        createComponent();

        const confirmButton: HTMLButtonElement = fixture.debugElement.query(
            By.css('button.btn-dark'),
        ).nativeElement;
        const description = fixture.debugElement.query(
            By.css('.visually-hidden[id$="-confirm-disabled-description"]'),
        );

        expect(confirmButton.getAttribute('aria-describedby')).toBe(
            `${electionIdentification}-write-in-confirm-disabled-description`,
        );
        expect(description).toBeTruthy();
    });

    it('should keep the confirmation disabled for a whitespace-only value', () => {
        createComponent();

        setRenderedValue('   ');

        expect(component.isConfirmDisabled).toBe(true);
        expect(
            fixture.debugElement.query(
                By.css('.visually-hidden[id$="-confirm-disabled-description"]'),
            ),
        ).toBeTruthy();
    });

    it('should emit confirmation payload and clear input when write-in is valid', () => {
        createComponent();
        const confirmed = jest.fn<void, [string]>();
        component.confirmed.subscribe(confirmed);

        component.formControl.setValue('john doe');
        component.confirm();

        expect(confirmed).toHaveBeenCalledWith('john doe');
        expect(component.formControl.value).toBe('');
    });

    it('should show validation errors after invalid confirmation and hide them when typing', () => {
        createComponent();

        setRenderedValue('johndoe');
        component.confirm();
        fixture.detectChanges();

        expect(component.showErrors()).toBe(true);
        expect(fixture.debugElement.query(By.css('p.text-warning'))).toBeTruthy();

        setRenderedValue('john doe');
        expect(component.showErrors()).toBe(false);
    });

    it('should report incorrect format validation errors on the control', () => {
        createComponent();

        component.formControl.setValue('johndoe');
        component.formControl.updateValueAndValidity();

        expect(component.formControl.errors).toEqual(
            expect.objectContaining({ incorrectFormat: true }),
        );
    });

    it('should report incorrect character validation errors on the control', () => {
        createComponent();

        component.formControl.setValue('john doe!');
        component.formControl.updateValueAndValidity();

        expect(component.formControl.errors).toEqual(
            expect.objectContaining({ incorrectCharacters: true }),
        );
    });

    it('should reject write-ins that were not selected in the primary election', () => {
        createComponent({ allowedWriteIns: new Set(['john roe']) });

        component.formControl.setValue('john doe');
        component.formControl.updateValueAndValidity();

        expect(component.formControl.errors).toEqual(
            expect.objectContaining({ notSelectedInPrimary: true }),
        );
    });

    it('should accept implicit write-ins', () => {
        createComponent({
            allowedWriteIns: new Set(['john roe']),
            implicitWriteInCandidates: ['john doe'],
        });

        component.formControl.setValue('john doe');
        component.formControl.updateValueAndValidity();

        expect(component.formControl.errors).toBeNull();
    });

    it('should accept padded write-ins that match after normalization', () => {
        createComponent({
            allowedWriteIns: new Set(['john roe']),
            implicitWriteInCandidates: ['john doe'],
        });

        ['  john   roe  ', ' john    doe '].forEach(value => {
            component.formControl.setValue(value);
            component.formControl.updateValueAndValidity();

            expect(component.formControl.errors).toBeNull();
        });
    });

    it('should render the invalid format message', () => {
        createComponent();

        setRenderedValue('johndoe');
        component.confirm();
        fixture.detectChanges();

        const alert = fixture.debugElement.query(By.css('p.text-warning'));

        expect(alert.nativeElement.textContent).toContain(
            'listandcandidates.writein.invalidformat',
        );
        expect(alert.nativeElement.textContent).toContain(
            'listandcandidates.writein.invalidformat.seeinfo',
        );
    });

    it('should render the invalid characters message', () => {
        createComponent();

        setRenderedValue('john doe!');
        component.confirm();
        fixture.detectChanges();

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
        });

        setRenderedValue('john doe');
        component.confirm();
        fixture.detectChanges();

        const alert = fixture.debugElement.query(By.css('p.text-warning'));

        expect(alert.nativeElement.textContent).toContain('listandcandidates.notinprimary');
    });

    it('should render the implicit write-ins in the primary-election message', () => {
        createComponent({
            allowedWriteIns: new Set(['john roe']),
            implicitWriteInCandidates: ['john doe', 'jane roe'],
        });

        setRenderedValue('jack black');
        component.confirm();
        fixture.detectChanges();

        const alert = fixture.debugElement.query(By.css('p.text-warning'));

        expect(alert.nativeElement.textContent).toContain(
            'listandcandidates.writein.notinprimaryandnotimplicit',
        );
        expect(alert.nativeElement.textContent).toContain('john doe, jane roe');
    });

    it('should delegate FAQ opening from the rendered error action', () => {
        createComponent();

        setRenderedValue('johndoe');
        component.confirm();
        fixture.detectChanges();

        fixture.debugElement.query(By.css('.btn-faq')).nativeElement.click();

        expect(faqService.showFAQ).toHaveBeenCalledWith(FAQSection.HowToUseWriteIns);
    });

    it('should clear validators on destroy', () => {
        createComponent();

        component.ngOnDestroy();

        expect(component.formControl.validator).toBeNull();
    });
});
