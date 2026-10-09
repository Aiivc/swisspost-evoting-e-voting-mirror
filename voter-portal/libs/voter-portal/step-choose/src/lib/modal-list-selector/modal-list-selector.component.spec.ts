/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { NgbCollapseModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { MockElectionInformation, MockList, mockTranslateText } from '@vp/shared-util-testing';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockModule, MockPipe } from 'ng-mocks';
import { ModalListSelectorComponent } from './modal-list-selector.component';

describe('ModalListSelectorComponent', () => {
    let component: ModalListSelectorComponent;
    let fixture: ComponentFixture<ModalListSelectorComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ModalListSelectorComponent],
        })
            .overrideComponent(ModalListSelectorComponent, {
                set: {
                    imports: [
                        FormsModule,
                        MockModule(NgbCollapseModule),
                        MockComponent(AnswerComponent),
                        MockPipe(TranslatePipe, value => value),
                        MockPipe(TranslateTextPipe, mockTranslateText),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ModalListSelectorComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput(
            'electionInformation',
            MockElectionInformation({ hasLists: true }),
        );
        fixture.componentRef.setInput('list', MockList());
        fixture.componentRef.setInput('showDetails', false);
        fixture.componentRef.setInput('wasPreviouslySelected', false);

        fixture.detectChanges();
    });

    function getRadio() {
        return fixture.debugElement.query(By.css('input[type="radio"]'));
    }

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should emit selectedChange when radio is clicked', () => {
        const selectedChangeSpy = jest.fn();
        component.selectedChange.subscribe(selectedChangeSpy);

        fixture.detectChanges();

        getRadio().nativeElement.click();
        fixture.detectChanges();

        expect(selectedChangeSpy).toHaveBeenCalled();
    });

    it('should not add highlighted class when wasPreviouslySelected is false', () => {
        const answer = fixture.debugElement.query(By.css('vp-answer'));
        expect(answer.classes['highlighted']).toBeFalsy();
    });

    it('should add highlighted class when wasPreviouslySelected is true', () => {
        fixture.componentRef.setInput('wasPreviouslySelected', true);
        fixture.detectChanges();

        const answer = fixture.debugElement.query(By.css('vp-answer'));
        expect(answer.classes['highlighted']).toBe(true);
    });

    it('should not show previously-selected badge when wasPreviouslySelected is false', () => {
        const badge = fixture.debugElement.query(By.css('.badge-previously-selected'));
        expect(badge).toBeNull();
    });

    it('should show previously-selected badge when wasPreviouslySelected is true', () => {
        fixture.componentRef.setInput('wasPreviouslySelected', true);
        fixture.detectChanges();

        const badge = fixture.debugElement.query(By.css('.badge-previously-selected'));
        expect(badge).toBeTruthy();
        expect(badge.nativeElement.textContent.trim()).toBe(
            'listandcandidates.chooselist.selected',
        );
    });
});
