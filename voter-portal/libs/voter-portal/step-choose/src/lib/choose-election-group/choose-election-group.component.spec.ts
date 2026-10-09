/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { mockSortBy } from '@vp/shared-util-testing';
import { ElectionTexts, SortByPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { ChooseElectionDirect } from '../choose-election-direct/choose-election-direct.component';
import { ChooseElectionComponent } from '../choose-election/choose-election.component';
import { ChooseFormService } from '../choose-form.service';
import { ChooseElectionGroupComponent } from './choose-election-group.component';

const MockChooseFormService = {
    buildElectionAnswers: jest.fn().mockReturnValue(new FormGroup({})),
};

describe('ChooseElectionGroupComponent', () => {
    let component: ChooseElectionGroupComponent;
    let fixture: ComponentFixture<ChooseElectionGroupComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ChooseElectionGroupComponent],
            providers: [MockProvider(ChooseFormService, MockChooseFormService)],
        })
            .overrideComponent(ChooseElectionGroupComponent, {
                set: {
                    imports: [
                        ReactiveFormsModule,
                        MockPipe(SortByPipe, mockSortBy),
                        MockComponent(ChooseElectionComponent),
                        MockComponent(ChooseElectionDirect),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ChooseElectionGroupComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('electionTexts', {
            electionGroupIdentification: 'test-election-group-id',
            electionGroupPosition: 1,
            electionsInformation: [
                {
                    election: { electionPosition: 1 },
                    lists: [{ listIdentification: 'list-1' }],
                },
                {
                    election: { electionPosition: 2 },
                    lists: [{ listIdentification: 'list-2' }],
                },
            ],
        } as unknown as ElectionTexts);

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should render the correct number of vp-choose-election components', () => {
        const chooseElectionComponents = fixture.debugElement.queryAll(
            By.css('vp-choose-election'),
        );
        expect(chooseElectionComponents.length).toBe(
            component.electionTexts().electionsInformation.length,
        );
    });
});
