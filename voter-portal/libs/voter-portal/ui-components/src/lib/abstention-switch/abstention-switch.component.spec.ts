/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component } from '@angular/core';
import { ComponentFixture, fakeAsync, TestBed, tick } from '@angular/core/testing';
import { FormArray, FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { NgbModal, NgbModalRef } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { MockPresentationGroups, mockTranslateText } from '@vp/shared-util-testing';
import {
    ElectionAnswers,
    PresentationGroup,
    PresentationGroupAnswers,
    TranslateTextPipe,
    VoteAnswers,
} from 'e-voting-libraries-ui-kit';
import { FormGroupFrom } from 'libs/voter-portal/util-types/src/lib/forms';
import { MockPipe, MockProvider } from 'ng-mocks';
import { AbstentionSwitchComponent } from './abstention-switch.component';

function createAnswers(abstention = false): FormGroupFrom<PresentationGroupAnswers> {
    return new FormGroup({
        presentationGroupIdentification: new FormControl('pg-1', { nonNullable: true }),
        position: new FormControl(1, { nonNullable: true }),
        abstention: new FormControl(abstention, { nonNullable: true }),
        voteAnswers: new FormArray<FormGroupFrom<VoteAnswers>>([]),
        electionAnswers: new FormArray<FormGroupFrom<ElectionAnswers>>([]),
    }) as FormGroupFrom<PresentationGroupAnswers>;
}

@Component({
    template: ` <vp-abstention-switch [presentationGroupAnswers]="answers" [group]="group" /> `,
    standalone: false,
})
class TestingHost {
    group: PresentationGroup = MockPresentationGroups({ abstentionAllowed: true });
    answers = createAnswers();
}

describe('AbstentionSwitchComponent', () => {
    let fixture: ComponentFixture<TestingHost>;
    let host: TestingHost;
    let modalRef: Partial<NgbModalRef>;
    let modalService: NgbModal;

    beforeEach(async () => {
        modalRef = {
            result: Promise.resolve(),
        };

        await TestBed.configureTestingModule({
            declarations: [
                TestingHost,
                AbstentionSwitchComponent,
                MockPipe(TranslatePipe, (key: string) => key),
                MockPipe(TranslateTextPipe, mockTranslateText),
            ],
            imports: [ReactiveFormsModule],
            providers: [MockProvider(NgbModal, { open: () => modalRef as NgbModalRef })],
        }).compileComponents();

        fixture = TestBed.createComponent(TestingHost);
        host = fixture.componentInstance;
        modalService = TestBed.inject(NgbModal);
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(host).toBeTruthy();
    });

    it('should render a checkbox with role switch and group-based id', () => {
        const checkbox = fixture.debugElement.query(By.css('input[type="checkbox"]'));
        expect(checkbox).toBeTruthy();
        expect(checkbox.nativeElement.getAttribute('role')).toBe('switch');
        expect(checkbox.nativeElement.id).toBe(
            `abstentionSwitch-${host.group.presentationGroupIdentification}`,
        );
    });

    it('should use abstention control from presentation group answers', () => {
        const component = fixture.debugElement.query(By.directive(AbstentionSwitchComponent))
            .componentInstance as AbstentionSwitchComponent;
        expect(component.abstentionControl()).toBe(host.answers.controls.abstention);
    });

    it('should re-enable the form when checkbox is unchecked', () => {
        host.answers.disable();
        fixture.detectChanges();

        const component = fixture.debugElement.query(By.directive(AbstentionSwitchComponent))
            .componentInstance as AbstentionSwitchComponent;

        const event = new MouseEvent('click');
        Object.defineProperty(event, 'target', {
            value: { checked: false },
        });

        component.confirmAbstention(event);

        expect(host.answers.enabled).toBe(true);
    });

    it('should open modal when checkbox is checked', () => {
        const openSpy = jest.spyOn(modalService, 'open').mockReturnValue(modalRef as NgbModalRef);

        const checkbox = fixture.debugElement.query(By.css('input'));
        const event = new MouseEvent('click');
        Object.defineProperty(event, 'target', {
            value: { checked: true },
        });
        const preventDefaultSpy = jest.spyOn(event, 'preventDefault');

        checkbox.triggerEventHandler('click', event);

        expect(preventDefaultSpy).toHaveBeenCalled();
        expect(openSpy).toHaveBeenCalledWith(expect.anything(), { size: 'lg' });
    });

    it('should reset and disable answers, then keep abstention enabled and true when confirmed', fakeAsync(() => {
        host.answers.controls.position.setValue(2);
        host.answers.controls.abstention.setValue(false);
        modalRef.result = Promise.resolve();
        jest.spyOn(modalService, 'open').mockReturnValue(modalRef as NgbModalRef);

        const checkbox = fixture.debugElement.query(By.css('input'));
        const event = new MouseEvent('click');
        Object.defineProperty(event, 'target', {
            value: { checked: true },
        });

        checkbox.triggerEventHandler('click', event);
        tick();

        expect(host.answers.controls.position.disabled).toBe(true);
        expect(host.answers.controls.abstention.enabled).toBe(true);
        expect(host.answers.controls.abstention.value).toBe(true);
    }));

    it('should not change answers when modal is dismissed', fakeAsync(() => {
        host.answers.controls.abstention.setValue(false);
        host.answers.controls.position.setValue(2);
        modalRef.result = Promise.reject();
        jest.spyOn(modalService, 'open').mockReturnValue(modalRef as NgbModalRef);

        const checkbox = fixture.debugElement.query(By.css('input'));
        const event = new MouseEvent('click');
        Object.defineProperty(event, 'target', {
            value: { checked: true },
        });

        checkbox.triggerEventHandler('click', event);
        tick();

        expect(host.answers.controls.position.value).toBe(2);
        expect(host.answers.controls.abstention.value).toBe(false);
        expect(host.answers.enabled).toBe(true);
    }));
});
