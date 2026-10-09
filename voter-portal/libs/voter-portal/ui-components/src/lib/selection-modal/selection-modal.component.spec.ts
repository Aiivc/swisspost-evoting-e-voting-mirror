/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal, NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { SelectionModalComponent } from './selection-modal.component';

describe('SelectionModalComponent', () => {
    let component: SelectionModalComponent;
    let fixture: ComponentFixture<SelectionModalComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [SelectionModalComponent],
            providers: [MockProvider(NgbActiveModal)],
        })
            .overrideComponent(SelectionModalComponent, {
                set: {
                    imports: [
                        FormsModule,
                        NgbCollapse,
                        MockPipe(TranslatePipe, (value: string) => value),
                        MockComponent(IconComponent),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(SelectionModalComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('title', 'Mock Title');

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should let the modal title receive the initial focus', () => {
        const modalTitle: HTMLElement = fixture.nativeElement.querySelector('.modal-title');

        expect(modalTitle.getAttribute('tabindex')).toBe('-1');
        expect(modalTitle.hasAttribute('ngbAutofocus')).toBe(true);
    });

    it('should hide the filters when scrolling down', () => {
        component.onScroll({ target: { scrollTop: 100 } } as unknown as Event);

        expect(component.areFiltersHidden()).toBe(true);
        expect(component.scrollY()).toBe(100);
    });

    it('should show the filters when scrolling up', () => {
        component.onScroll({ target: { scrollTop: 100 } } as unknown as Event);

        component.onScroll({ target: { scrollTop: 50 } } as unknown as Event);

        expect(component.areFiltersHidden()).toBe(false);
        expect(component.scrollY()).toBe(50);
    });
});

@Component({
    imports: [SelectionModalComponent],
    template: `
        <vp-selection-modal title="Mock Title">
            <ng-container filters>
                <input type="checkbox" [checked]="checked()" />
                <input type="text" [value]="text()" />
                <select>
                    <option value="">All</option>
                    <option value="a">A</option>
                </select>
            </ng-container>
        </vp-selection-modal>
    `,
})
class TestHostComponent {
    readonly checked = signal(false);
    readonly text = signal('');
}

describe('SelectionModalComponent active filter count', () => {
    let fixture: ComponentFixture<TestHostComponent>;
    let modal: SelectionModalComponent;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [TestHostComponent],
            providers: [MockProvider(NgbActiveModal)],
        })
            .overrideComponent(SelectionModalComponent, {
                set: {
                    imports: [
                        FormsModule,
                        NgbCollapse,
                        MockPipe(TranslatePipe, (value: string) => value),
                        MockComponent(IconComponent),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(TestHostComponent);
        fixture.detectChanges();
        await fixture.whenStable();

        modal = fixture.debugElement.children[0].componentInstance;
    });

    it('should count no filled filters initially', () => {
        expect(modal.activeFilterCount()).toBe(0);
    });

    it('should count a checked checkbox as a filled filter', () => {
        fixture.componentInstance.checked.set(true);
        fixture.detectChanges();

        modal.updateActiveFilterCount();

        expect(modal.activeFilterCount()).toBe(1);
    });

    it('should count a non-empty text input as a filled filter', () => {
        fixture.componentInstance.text.set('abc');
        fixture.detectChanges();

        modal.updateActiveFilterCount();

        expect(modal.activeFilterCount()).toBe(1);
    });

    it('should not count a select left on its default option', () => {
        const select: HTMLSelectElement = fixture.nativeElement.querySelector('select');
        select.selectedIndex = 0;

        modal.updateActiveFilterCount();

        expect(modal.activeFilterCount()).toBe(0);
    });

    it('should count a select with a non-default option selected', () => {
        const select: HTMLSelectElement = fixture.nativeElement.querySelector('select');
        select.selectedIndex = 1;

        modal.updateActiveFilterCount();

        expect(modal.activeFilterCount()).toBe(1);
    });

    it('should count every filled filter', () => {
        fixture.componentInstance.checked.set(true);
        fixture.componentInstance.text.set('abc');
        fixture.detectChanges();

        const select: HTMLSelectElement = fixture.nativeElement.querySelector('select');
        select.selectedIndex = 1;

        modal.updateActiveFilterCount();

        expect(modal.activeFilterCount()).toBe(3);
    });
});
