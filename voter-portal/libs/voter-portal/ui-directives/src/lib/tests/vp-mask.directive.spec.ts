/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { provideNgxMask } from 'ngx-mask';
import { VpMaskDirective } from '../vp-mask.directive';

@Component({
    template: `<textarea mask="AAAA AAAA" [formControl]="control"></textarea>`,
    imports: [VpMaskDirective, ReactiveFormsModule],
})
class TestComponent {
    control = new FormControl('');
}

describe('VpMaskDirective', () => {
    let fixture: ComponentFixture<TestComponent>;
    let component: TestComponent;
    let textarea: HTMLTextAreaElement;

    beforeEach(async () => {
        jest.useFakeTimers();

        await TestBed.configureTestingModule({
            imports: [TestComponent],
            providers: [...provideNgxMask()],
        }).compileComponents();

        fixture = TestBed.createComponent(TestComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();

        textarea = fixture.debugElement.query(By.css('textarea')).nativeElement;
    });

    afterEach(() => {
        jest.useRealTimers();
    });

    it('should delete the character before the mask space on backspace', () => {
        component.control.setValue('AAAABBBB');
        fixture.detectChanges();

        textarea.value = 'AAAA BBBB';
        textarea.setSelectionRange(4, 5);

        textarea.dispatchEvent(new KeyboardEvent('keydown', { key: 'Backspace', bubbles: true }));

        expect(component.control.value).toBe('AAABBBB');
    });

    it('should not interfere with backspace when cursor is not after a mask space', () => {
        component.control.setValue('AAAABBBB');
        fixture.detectChanges();

        textarea.value = 'AAAA BBBB';
        textarea.setSelectionRange(3, 3);

        textarea.dispatchEvent(new KeyboardEvent('keydown', { key: 'Backspace', bubbles: true }));

        expect(component.control.value).toBe('AAAABBBB');
    });
});
