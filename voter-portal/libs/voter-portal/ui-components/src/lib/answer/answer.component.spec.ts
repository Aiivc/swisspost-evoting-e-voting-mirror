/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, DebugElement } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { AnswerComponent } from './answer.component';

@Component({
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: false,
    template: `
        <vp-answer [isActive]="isActive">
            <input type="checkbox" />
        </vp-answer>
    `,
})
class TestingHostComponent {
    isActive = false;
}

describe('AnswerComponent', () => {
    let component: TestingHostComponent;
    let answer: DebugElement;
    let fixture: ComponentFixture<TestingHostComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            declarations: [TestingHostComponent],
            imports: [AnswerComponent],
        }).compileComponents();

        fixture = TestBed.createComponent(TestingHostComponent);
        component = fixture.componentInstance;

        answer = fixture.debugElement.query(By.directive(AnswerComponent));

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should bind isActive to class active', () => {
        component.isActive = true;
        fixture.detectChanges();
        expect(answer.classes['active']).toBeTruthy();

        component.isActive = false;
        fixture.detectChanges();
        expect(answer.classes['active']).toBeFalsy();
    });

    describe('click handling', () => {
        let formControl: DebugElement;

        beforeEach(() => {
            formControl = answer.query(By.css('input'));
        });

        it('should trigger a click on the radio button when the component is clicked', () => {
            const clickSpy = jest.fn();
            formControl.nativeElement.addEventListener('click', clickSpy);
            answer.nativeElement.click();
            expect(clickSpy).toHaveBeenCalledTimes(1);
        });

        it('should trigger a single click when the form control is clicked', () => {
            const clickSpy = jest.fn();
            formControl.nativeElement.addEventListener('click', clickSpy);
            formControl.nativeElement.click();
            expect(clickSpy).toHaveBeenCalledTimes(1);
        });
    });
});
