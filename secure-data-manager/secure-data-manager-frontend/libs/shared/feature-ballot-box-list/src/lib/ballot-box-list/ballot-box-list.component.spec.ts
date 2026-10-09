/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideMockActivatedRoute, provideTestTranslate } from '@sdm/shared-util-testing';
import { BallotBoxListComponent } from './ballot-box-list.component';

describe('BallotBoxListComponent', () => {
    let component: BallotBoxListComponent;
    let fixture: ComponentFixture<BallotBoxListComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [BallotBoxListComponent],
            providers: [provideTestTranslate(), provideMockActivatedRoute()],
        }).compileComponents();

        fixture = TestBed.createComponent(BallotBoxListComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('ballotBoxes', new Set());
        fixture.componentRef.setInput('describedById', 'mockDescribedById');

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
