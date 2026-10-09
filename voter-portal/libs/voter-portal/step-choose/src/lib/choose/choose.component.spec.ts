/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormArray, FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { TranslateModule } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    mockConcat,
    MockPresentationGroups,
    mockSortBy,
    MockStoreProvider,
    MockTranslateServiceProvider,
    RandomArray,
} from '@vp/shared-util-testing';
import {
    AbstentionSwitchComponent,
    FooterComponentComponent,
    PresentationGroupComponent,
} from '@vp/voter-portal-ui-components';
import { ConcatPipe, PresentationGroup, SortByPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockModule, MockPipe, MockProvider } from 'ng-mocks';
import { ChooseElectionGroupComponent } from '../choose-election-group/choose-election-group.component';
import { ChooseFormService } from '../choose-form.service';
import { ChooseVoteComponent } from '../choose-vote/choose-vote.component';
import { ChooseComponent } from './choose.component';

const MockPresentationGroupComponent = MockComponent(PresentationGroupComponent);
const MockAbstentionSwitchComponent = MockComponent(AbstentionSwitchComponent);

class MockState {
    presentationGroups: PresentationGroup[];

    constructor() {
        this.presentationGroups = RandomArray(() => MockPresentationGroups());
    }
}

const MockChooseFormService = {
    buildVoterAnswers: jest.fn().mockImplementation(
        (groups: PresentationGroup[]) =>
            new FormGroup({
                presentationGroupAnswers: new FormArray(
                    groups.map(
                        g =>
                            new FormGroup({
                                presentationGroupIdentification: new FormControl(
                                    g.presentationGroupIdentification,
                                ),
                                position: new FormControl(g.position),
                                abstention: new FormControl(false),
                                voteAnswers: new FormArray([]),
                                electionAnswers: new FormArray([]),
                            }),
                    ),
                ),
            }),
    ),
};

describe('ChooseComponent', () => {
    let component: ChooseComponent;
    let fixture: ComponentFixture<ChooseComponent>;
    let initialState: MockState;

    beforeEach(async () => {
        initialState = new MockState();

        await TestBed.configureTestingModule({
            declarations: [
                ChooseComponent,
                MockComponent(ChooseVoteComponent),
                MockComponent(ChooseElectionGroupComponent),
                MockComponent(FooterComponentComponent),
                MockPipe(SortByPipe, mockSortBy),
                MockPipe(ConcatPipe, mockConcat),
            ],
            imports: [
                ReactiveFormsModule,
                MockModule(TranslateModule),
                MockComponent(IconComponent),
            ],
            providers: [MockStoreProvider(initialState), MockTranslateServiceProvider({})],
        })
            .overrideComponent(ChooseComponent, {
                remove: {
                    imports: [PresentationGroupComponent, AbstentionSwitchComponent],
                },
                add: {
                    imports: [
                        MockPresentationGroupComponent,
                        MockAbstentionSwitchComponent,
                        MockPipe(SortByPipe, mockSortBy),
                        MockPipe(ConcatPipe, mockConcat),
                    ],
                },
            })
            .overrideComponent(ChooseComponent, {
                set: {
                    providers: [MockProvider(ChooseFormService, MockChooseFormService)],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ChooseComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should render a vp-presentation-group for each presentation group', () => {
        const groupComponents = fixture.debugElement.queryAll(By.css('vp-presentation-group'));
        expect(groupComponents).toHaveLength(initialState.presentationGroups.length);
    });

    it('should pass the group input to each vp-presentation-group', () => {
        const groupComponents = fixture.debugElement.queryAll(
            By.directive(MockPresentationGroupComponent),
        );
        groupComponents.forEach((groupEl, index) => {
            expect(groupEl.componentInstance.group()).toEqual(
                initialState.presentationGroups[index],
            );
        });
    });
});
