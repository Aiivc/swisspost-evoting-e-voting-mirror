/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, fakeAsync, flushMicrotasks, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockTranslateServiceProvider } from '@vp/shared-util-testing';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { MockComponent, MockPipe } from 'ng-mocks';
import { WriteInSelectorComponent } from './write-in-selector.component';

describe('WriteInSelectorComponent', () => {
    let component: WriteInSelectorComponent;
    let fixture: ComponentFixture<WriteInSelectorComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [WriteInSelectorComponent],
            providers: [MockTranslateServiceProvider({})],
        })
            .overrideComponent(WriteInSelectorComponent, {
                set: {
                    imports: [
                        MockComponent(AnswerComponent),
                        MockComponent(IconComponent),
                        MockPipe(TranslatePipe, (value: string) => value),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(WriteInSelectorComponent);
        component = fixture.componentInstance;
        fixture.nativeElement.getAnimations = jest.fn().mockReturnValue([]);
        fixture.componentRef.setInput('writeIn', 'Jane Doe');
        fixture.componentRef.setInput('isSelected', true);
        fixture.detectChanges();
    });

    function getCheckbox(): HTMLInputElement {
        return fixture.debugElement.query(By.css('input[type="checkbox"]')).nativeElement;
    }

    it('should render a selected write-in', () => {
        expect(getCheckbox().checked).toBe(true);
        expect(getCheckbox().classList.contains('disabled')).toBe(false);
        expect(getCheckbox().getAttribute('disabled')).toBeNull();
    });

    it('should disable unselected write-ins at mandate limit', () => {
        fixture.componentRef.setInput('isSelected', false);
        fixture.componentRef.setInput('isAtMandateLimit', true);
        fixture.detectChanges();

        expect(getCheckbox().checked).toBe(false);
        expect(getCheckbox().classList.contains('disabled')).toBe(true);
        expect(getCheckbox().getAttribute('disabled')).toBeDefined();
    });

    it('should render a selected readonly write-in', () => {
        fixture.componentRef.setInput('isReadonly', true);
        fixture.detectChanges();

        expect(getCheckbox().checked).toBe(true);
        expect(getCheckbox().disabled).toBe(true);
        expect(fixture.debugElement.query(By.css('button'))).toBeNull();
    });

    it('should emit selection changes', () => {
        const toggled = jest.spyOn(component.toggled, 'emit');
        getCheckbox().click();

        expect(toggled).toHaveBeenCalledWith(false);
    });

    it('should emit modify and remove actions', fakeAsync(() => {
        const modified = jest.spyOn(component.modified, 'emit');
        const removed = jest.spyOn(component.deleted, 'emit');
        const buttons = fixture.debugElement.queryAll(By.css('button'));

        buttons[0].nativeElement.click();
        buttons[1].nativeElement.click();
        flushMicrotasks();

        expect(modified).toHaveBeenCalled();
        expect(removed).toHaveBeenCalled();
    }));
});
