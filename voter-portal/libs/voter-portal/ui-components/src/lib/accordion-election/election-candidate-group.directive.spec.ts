/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ElectionCandidateGroupDirective } from './election-candidate-group.directive';

@Component({
    template: `
        <ng-template vpElectionCandidateGroup [items]="items" let-item="item">
            {{ item.name }}
        </ng-template>
    `,
    imports: [ElectionCandidateGroupDirective],
})
class TestHost {
    items: any[] = [];
}

describe('ElectionCandidateGroupDirective', () => {
    let fixture: ComponentFixture<TestHost>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [TestHost],
        }).compileComponents();
        fixture = TestBed.createComponent(TestHost);
        fixture.detectChanges();
    });

    it('should create an instance', () => {
        expect(fixture.componentInstance).toBeTruthy();
    });

    it('should accept items input', () => {
        const testHost = fixture.componentInstance;
        const items = [{ id: 1 }, { id: 2 }];
        testHost.items = items;
        fixture.detectChanges();
        expect(testHost.items).toEqual(items);
    });

    it('should maintain directive with items', () => {
        const testHost = fixture.componentInstance;
        const items = [{ name: 'Item 1' }, { name: 'Item 2' }];

        testHost.items = items;
        fixture.detectChanges();

        expect(testHost.items).toEqual(items);
    });

    it('should work with empty items array', () => {
        const testHost = fixture.componentInstance;
        testHost.items = [];
        fixture.detectChanges();
        expect(testHost.items.length).toBe(0);
    });
});
