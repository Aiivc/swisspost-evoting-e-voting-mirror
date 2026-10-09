/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ControlContainer, FormArray, FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { MockElectionTexts, mockSortBy } from '@vp/shared-util-testing';
import { SortByPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockModule, MockPipe, MockProvider } from 'ng-mocks';
import { VerifyElectionComponent } from '../verify-election/verify-election.component';
import { VerifyElectionGroupComponent } from './verify-election-group.component';

describe('VerifyElectionGroupComponent', () => {
    let component: VerifyElectionGroupComponent;
    let fixture: ComponentFixture<VerifyElectionGroupComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            declarations: [
                VerifyElectionGroupComponent,
                MockComponent(VerifyElectionComponent),
                MockPipe(SortByPipe, mockSortBy),
            ],
            imports: [MockModule(ReactiveFormsModule)],
            providers: [
                FormBuilder,
                MockProvider(ControlContainer, {
                    control: new FormArray([]),
                }),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(VerifyElectionGroupComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('electionTexts', MockElectionTexts());

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should render the correct number of vp-verify-election components', () => {
        const verifyElectionComponents = fixture.debugElement.queryAll(
            By.css('vp-verify-election'),
        );
        expect(verifyElectionComponents.length).toBe(
            component.electionTexts().electionsInformation.length,
        );
    });
});
