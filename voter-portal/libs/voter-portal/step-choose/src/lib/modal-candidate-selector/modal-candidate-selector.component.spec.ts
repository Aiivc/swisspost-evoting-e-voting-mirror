/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockElectionInformation, RandomItem } from '@vp/shared-util-testing';
import { Candidate, ElectionInformation, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { ModalCandidateSelectorComponent } from './modal-candidate-selector.component';

describe('ModalCandidateSelectorComponent', () => {
    let component: ModalCandidateSelectorComponent;
    let fixture: ComponentFixture<ModalCandidateSelectorComponent>;
    let electionInformation: ElectionInformation;
    let candidate: Candidate;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                ModalCandidateSelectorComponent,
                MockPipe(TranslateTextPipe, v => (typeof v === 'string' ? v : '')),
                MockPipe(TranslatePipe, v => v),
                MockComponent(IconComponent),
            ],
        }).compileComponents();

        electionInformation = MockElectionInformation({
            minimumCandidateAccumulation: 2,
        });
        candidate = RandomItem(electionInformation.candidates);

        fixture = TestBed.createComponent(ModalCandidateSelectorComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.componentRef.setInput('chosenCandidate', {
            candidateIdentification: candidate.candidateIdentification,
        });
        fixture.componentRef.setInput('allChosenCandidates', []);
        fixture.componentRef.setInput('readonlyCandidates', []);
        fixture.componentRef.setInput('allowedCandidateIds', undefined);
        fixture.componentRef.setInput('isSelectionFull', false);
        fixture.detectChanges();
    });

    function getCheckbox(): HTMLInputElement {
        return fixture.debugElement.query(By.css('input[type=checkbox]')).nativeElement;
    }

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should compute isEligible based on allowedCandidateIds', () => {
        fixture.componentRef.setInput('allowedCandidateIds', undefined);
        fixture.detectChanges();
        expect(component.isEligible()).toBe(true);

        fixture.componentRef.setInput(
            'allowedCandidateIds',
            new Set([component.candidate().candidateIdentification]),
        );
        fixture.detectChanges();
        expect(component.isEligible()).toBe(true);

        fixture.componentRef.setInput('allowedCandidateIds', new Set(['other-id']));
        fixture.detectChanges();
        expect(component.isEligible()).toBe(false);
    });

    it('should render a disabled checkbox when the candidate is not eligible and not selected', () => {
        fixture.componentRef.setInput('allowedCandidateIds', new Set(['other-id']));
        fixture.componentRef.setInput('allChosenCandidates', []);
        fixture.componentRef.setInput('isSelectionFull', false);
        fixture.detectChanges();

        expect(component.isEligible()).toBe(false);
        expect(getCheckbox().getAttribute('aria-disabled')).toBe('true');
        expect(getCheckbox().getAttribute('aria-describedby')).toBe(
            `selector-disabled-message-${candidate.candidateIdentification}-not-eligible`,
        );
    });

    it('should render a disabled checkbox when selection is full and candidate is not selected', () => {
        fixture.componentRef.setInput('allChosenCandidates', []);
        fixture.componentRef.setInput('isSelectionFull', true);
        fixture.detectChanges();

        expect(getCheckbox().getAttribute('aria-disabled')).toBe('true');
        expect(getCheckbox().getAttribute('aria-describedby')).toBe(
            `selector-disabled-message-${candidate.candidateIdentification}-selection-full`,
        );
    });

    it('should render enabled checkbox when candidate is eligible and not at limit', () => {
        fixture.componentRef.setInput('allowedCandidateIds', undefined);
        fixture.componentRef.setInput('allChosenCandidates', []);
        fixture.componentRef.setInput('isSelectionFull', false);
        fixture.detectChanges();

        expect(getCheckbox().getAttribute('aria-disabled')).toBe('false');
    });

    it('should render a disabled checkbox when the candidate is not eligible', () => {
        fixture.componentRef.setInput('allowedCandidateIds', new Set(['other-id']));
        fixture.detectChanges();

        expect(getCheckbox().getAttribute('aria-disabled')).toBe('true');
    });

    it('should render an enabled checked checkbox when the candidate is selected on the current position', () => {
        fixture.componentRef.setInput('allowedCandidateIds', undefined);
        fixture.componentRef.setInput('allChosenCandidates', [
            { candidateIdentification: candidate.candidateIdentification },
        ]);
        fixture.detectChanges();

        expect(getCheckbox().getAttribute('aria-disabled')).toBe('false');
        expect(getCheckbox().checked).toBe(true);
        expect(getCheckbox().getAttribute('aria-describedby')).toBeNull();
    });

    it('should render a disabled checkbox when selection is full and candidate is not selected on the current position', () => {
        fixture.componentRef.setInput('allowedCandidateIds', undefined);
        fixture.componentRef.setInput('isSelectionFull', true);
        fixture.componentRef.setInput('allChosenCandidates', []);
        fixture.detectChanges();

        expect(getCheckbox().getAttribute('aria-disabled')).toBe('true');
        expect(getCheckbox().getAttribute('aria-describedby')).toBe(
            `selector-disabled-message-${candidate.candidateIdentification}-selection-full`,
        );
    });

    it('should reference already-selected message when candidate is readonly', () => {
        fixture.componentRef.setInput('readonlyCandidates', [
            { candidateIdentification: candidate.candidateIdentification },
        ]);
        fixture.detectChanges();

        expect(getCheckbox().getAttribute('aria-disabled')).toBe('true');
        expect(getCheckbox().getAttribute('aria-describedby')).toBe(
            `selector-disabled-message-${candidate.candidateIdentification}-already-selected`,
        );
    });

    it('should scope message ids to the candidate list when the candidate is selected in another list', () => {
        const selectedInOtherList = {
            candidateIdentification: candidate.candidateIdentification,
            candidateListIdentification: 'list-a',
        };
        fixture.componentRef.setInput('chosenCandidate', {
            candidateIdentification: candidate.candidateIdentification,
            candidateListIdentification: 'list-b',
        });
        fixture.componentRef.setInput('allChosenCandidates', [selectedInOtherList]);
        fixture.componentRef.setInput('readonlyCandidates', [selectedInOtherList]);
        fixture.detectChanges();

        const messageId = `selector-disabled-message-list-b-${candidate.candidateIdentification}-already-selected`;
        expect(getCheckbox().getAttribute('aria-describedby')).toBe(messageId);
        expect(fixture.debugElement.query(By.css(`[id="${messageId}"]`))).toBeTruthy();
    });

    it('should reference both messages when not eligible and selection is full', () => {
        fixture.componentRef.setInput('readonlyCandidates', []);
        fixture.componentRef.setInput('allowedCandidateIds', new Set(['other-id']));
        fixture.componentRef.setInput('isSelectionFull', true);
        fixture.componentRef.setInput('allChosenCandidates', []);
        fixture.detectChanges();

        expect(getCheckbox().getAttribute('aria-describedby')).toBe(
            `selector-disabled-message-${candidate.candidateIdentification}-not-eligible selector-disabled-message-${candidate.candidateIdentification}-selection-full`,
        );
    });

    it('should emit selectedChange when an enabled checkbox is clicked', () => {
        fixture.componentRef.setInput('allowedCandidateIds', undefined);
        fixture.componentRef.setInput('allChosenCandidates', []);
        fixture.componentRef.setInput('isSelectionFull', false);
        fixture.detectChanges();

        const emitSpy = jest.spyOn(component.selectedChange, 'emit');
        getCheckbox().click();

        expect(emitSpy).toHaveBeenCalled();
    });
});
