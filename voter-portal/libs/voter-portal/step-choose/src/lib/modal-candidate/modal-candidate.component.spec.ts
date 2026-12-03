/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
    MockCandidate,
    MockElectionInformation,
    MockList,
    mockTranslateText,
} from '@vp/shared-util-testing';
import {
    ClearableInputComponent,
    ListDetailsComponent,
    SelectionModalComponent,
} from '@vp/voter-portal-ui-components';
import {
    Candidate,
    CandidatePosition,
    Eligibility,
    List,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider, ngMocks } from 'ng-mocks';
import { ModalCandidateSelectorComponent } from '../modal-candidate-selector/modal-candidate-selector.component';
import { WriteInInputComponent } from '../write-in-input/write-in-input.component';
import { WriteInSelectorComponent } from '../write-in-selector/write-in-selector.component';
import { ModalCandidateComponent } from './modal-candidate.component';

describe('ModalCandidateComponent', () => {
    let component: ModalCandidateComponent;
    let fixture: ComponentFixture<ModalCandidateComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ModalCandidateComponent],
            providers: [MockProvider(NgbActiveModal)],
        })
            .overrideComponent(ModalCandidateComponent, {
                set: {
                    imports: [
                        CommonModule,
                        ReactiveFormsModule,
                        FormsModule,
                        MockComponent(SelectionModalComponent),
                        MockComponent(ClearableInputComponent),
                        MockComponent(ListDetailsComponent),
                        MockComponent(IconComponent),
                        MockComponent(ModalCandidateSelectorComponent),
                        MockComponent(WriteInInputComponent),
                        MockComponent(WriteInSelectorComponent),
                        MockPipe(TranslatePipe, (value: string) => value),
                        MockPipe(TranslateTextPipe, mockTranslateText),
                    ],
                    providers: [MockProvider(TranslateTextPipe, { transform: mockTranslateText })],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ModalCandidateComponent);
        component = fixture.componentInstance;

        component.electionInformation = MockElectionInformation({ hasLists: true });
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should sort candidates by position then eligibility when there are no lists', () => {
        const explicitPos1 = MockCandidate({
            eligibility: Eligibility.EXPLICIT,
            position: 1,
        });
        const implicitPos2 = MockCandidate({
            eligibility: Eligibility.IMPLICIT,
            position: 2,
        });
        const implicitPos3 = MockCandidate({
            eligibility: Eligibility.IMPLICIT,
            position: 3,
        });

        component.electionInformation.candidates = [implicitPos3, explicitPos1, implicitPos2];
        component.electionInformation.lists = [];

        component.ngAfterContentInit();

        // Implicit candidates first (sorted by position), then explicit (sorted by position)
        expect(
            (component as any).sortedCandidates().map((c: any) => c.candidateIdentification),
        ).toEqual([
            implicitPos2.candidateIdentification,
            implicitPos3.candidateIdentification,
            explicitPos1.candidateIdentification,
        ]);
    });

    it('should sort candidates by positionOnList when there are lists', () => {
        const candidateA = MockCandidate();
        const candidateB = MockCandidate();
        const candidateC = MockCandidate();

        component.electionInformation.candidates = [candidateA, candidateB, candidateC];
        component.electionInformation.lists = [
            {
                ...MockElectionInformation({ hasLists: true }).lists[0],
                candidatePositions: [
                    {
                        candidateIdentification: candidateC.candidateIdentification,
                        positionOnList: 1,
                    } as CandidatePosition,
                    {
                        candidateIdentification: candidateA.candidateIdentification,
                        positionOnList: 2,
                    } as CandidatePosition,
                ],
            } as List,
            {
                ...MockElectionInformation({ hasLists: true }).lists[0],
                listIdentification: 'list-2',
                candidatePositions: [
                    {
                        candidateIdentification: candidateB.candidateIdentification,
                        positionOnList: 1,
                    } as CandidatePosition,
                ],
            } as List,
        ];

        component.ngAfterContentInit();

        // Sorted by positionOnList within each list, lists in order
        expect(
            (component as any).sortedCandidates().map((c: any) => c.candidateIdentification),
        ).toEqual([
            candidateC.candidateIdentification,
            candidateA.candidateIdentification,
            candidateB.candidateIdentification,
        ]);
    });

    it('should expose search result properties', async () => {
        component.filters.controls.name.setValue('Alice');
        fixture.detectChanges();
        // searchResults is debounced by 1000ms, so wait for the real timer to emit
        await new Promise(resolve => setTimeout(resolve, 1100));

        expect(component.searchResults()).toEqual({
            found: component.filteredCandidates().length,
            total: component.electionInformation.candidates.length,
            term: 'Alice',
        });
    });

    describe('filters', () => {
        let johnDoe: Candidate;
        let janeSmith: Candidate;
        let randomList: List;

        beforeEach(() => {
            johnDoe = MockCandidate({ displayCandidateLine1: 'John Doe' });
            janeSmith = MockCandidate({ displayCandidateLine1: 'Jane Smith' });
            component.electionInformation.candidates = [johnDoe, janeSmith];

            const lists = component.electionInformation.lists as List[];
            if (!lists[1]) {
                lists.push({
                    ...lists[0],
                    listIdentification: 'list-2',
                    candidatePositions: [],
                });
            }
            lists[0].candidatePositions = [
                {
                    candidateIdentification: johnDoe.candidateIdentification,
                    positionOnList: 1,
                } as CandidatePosition,
            ];
            randomList = lists[1];
            randomList.candidatePositions = [
                {
                    candidateIdentification: janeSmith.candidateIdentification,
                    positionOnList: 1,
                } as CandidatePosition,
            ];

            component.ngAfterContentInit();
        });

        it('should filter candidates based on name search', () => {
            component.filters.controls.name.setValue('john');

            expect(component.filteredCandidates().map(c => c.candidateIdentification)).toEqual([
                johnDoe.candidateIdentification,
            ]);
        });

        it('should filter candidates ignoring accents and diacritics', () => {
            const gregoire = MockCandidate({
                displayCandidateLine1: 'Grégoire Søren',
            });
            component.electionInformation.candidates = [johnDoe, janeSmith, gregoire];
            (component as any).sortedCandidates.set([johnDoe, janeSmith, gregoire]);

            component.filters.controls.name.setValue('gregoire soren');

            expect(component.filteredCandidates()).toEqual([gregoire]);
        });

        it('should filter candidates based on selectedOnly', () => {
            component.addedCandidates.set([
                { candidateIdentification: johnDoe.candidateIdentification },
            ]);

            component.filters.controls.selectedOnly.setValue(true);
            expect(component.filteredCandidates().map(c => c.candidateIdentification)).toEqual([
                johnDoe.candidateIdentification,
            ]);

            component.filters.controls.selectedOnly.setValue(false);
            expect(component.filteredCandidates().map(c => c.candidateIdentification)).toEqual([
                johnDoe.candidateIdentification,
                janeSmith.candidateIdentification,
            ]);
        });

        it('should show only the selected candidate list pair when filtering on selectedOnly', () => {
            const lists = component.electionInformation.lists as List[];
            lists[0].candidatePositions = [
                {
                    candidateIdentification: johnDoe.candidateIdentification,
                    candidateListIdentification: 'list-1-john',
                    positionOnList: 1,
                } as CandidatePosition,
            ];
            lists[1].candidatePositions = [
                {
                    candidateIdentification: johnDoe.candidateIdentification,
                    candidateListIdentification: 'list-2-john',
                    positionOnList: 1,
                } as CandidatePosition,
            ];
            component.ngAfterContentInit();

            component.addedCandidates.set([
                {
                    candidateIdentification: johnDoe.candidateIdentification,
                    candidateListIdentification: 'list-2-john',
                },
            ]);
            component.filters.controls.selectedOnly.setValue(true);

            expect(component.filteredCandidates()).toEqual([
                {
                    candidateIdentification: johnDoe.candidateIdentification,
                    candidateListIdentification: 'list-2-john',
                },
            ]);
        });

        it('should filter candidates by list identification', () => {
            component.filters.controls.list.setValue(randomList.listIdentification);

            const candidates = component
                .filteredCandidatesByList()
                .flatMap(group => group.candidates);
            expect(candidates.map(c => c.candidateIdentification)).toEqual([
                janeSmith.candidateIdentification,
            ]);
        });
    });

    describe('list unions', () => {
        const listUnion = {
            listUnionIdentification: 'union-1',
            listUnionDescription: { DE: 'Union', FR: 'Union', IT: 'Union', RM: 'Union' },
            listUnionType: 1,
            referencedList: [],
        };

        function setUpElection(listUnions: unknown[]) {
            const candidate = MockCandidate();
            const list = MockList({ displayListLine2: 'Listenverbindung: 02a, 02b' });
            list.candidatePositions = [
                {
                    candidateIdentification: candidate.candidateIdentification,
                    positionOnList: 1,
                } as CandidatePosition,
            ];

            component.electionInformation = {
                ...component.electionInformation,
                candidates: [candidate],
                lists: [list],
                listUnions: listUnions as never,
            };

            component.ngAfterContentInit();
            // force the filter-driven computeds to re-evaluate with the new election data
            component.filters.controls.name.setValue('');
            fixture.detectChanges();

            return list;
        }

        function getSwitch() {
            return fixture.debugElement.query(By.css('#candidate-filter--show-connections'));
        }

        it('should hide the switch when no list unions exist', () => {
            setUpElection([]);

            expect(getSwitch()).toBeNull();
        });

        it('should show the switch, off by default, when list unions exist', () => {
            setUpElection([listUnion]);

            expect(getSwitch()).toBeTruthy();
            expect(component.showUnions()).toBe(false);
        });

        it('should pass the list and the switch state to the list details', () => {
            const list = setUpElection([listUnion]);

            const listDetails = fixture.debugElement.query(By.css('vp-list-details'));
            expect(listDetails).toBeTruthy();
            expect(ngMocks.input(listDetails, 'list')).toBe(list);
            expect(ngMocks.input(listDetails, 'showDetails')).toBe(false);

            component.showUnions.set(true);
            fixture.detectChanges();

            expect(ngMocks.input(listDetails, 'showDetails')).toBe(true);
        });
    });

    describe('selection and accumulation behavior', () => {
        beforeEach(() => {
            component.electionInformation = MockElectionInformation({ hasLists: false });
            component.ngAfterContentInit();
        });

        it('should keep accumulation of existing candidates when adding a new candidate', () => {
            const [first, second, third] = (component as any).sortedCandidates();
            expect(first).toBeDefined();
            expect(second).toBeDefined();
            expect(third).toBeDefined();
            component.addedCandidates.set([first, first, second, second]);

            component.toggleCandidate(third);

            expect(component.addedCandidates().map(c => c.candidateIdentification)).toEqual([
                first.candidateIdentification,
                first.candidateIdentification,
                second.candidateIdentification,
                second.candidateIdentification,
                third.candidateIdentification,
            ]);
        });

        it('should keep accumulation of another candidate when deselecting a different candidate', () => {
            const [first, second] = (component as any).sortedCandidates();
            expect(first).toBeDefined();
            expect(second).toBeDefined();
            component.addedCandidates.set([first, first, second]);

            component.toggleCandidate(second);

            expect(component.addedCandidates().map(c => c.candidateIdentification)).toEqual([
                first.candidateIdentification,
                first.candidateIdentification,
            ]);
        });

        it('should keep existing accumulations when selecting another candidate through modal actions', () => {
            const [first, second, third] = (component as any).sortedCandidates();
            expect(first).toBeDefined();
            expect(second).toBeDefined();
            expect(third).toBeDefined();

            component.toggleCandidate(first);
            component.toggleCandidate(second);
            component.accumulateCandidate(first);
            component.toggleCandidate(third);

            expect(component.addedCandidates().map(c => c.candidateIdentification)).toEqual([
                first.candidateIdentification,
                first.candidateIdentification,
                second.candidateIdentification,
                third.candidateIdentification,
            ]);
        });

        it('should keep accumulated candidate when deselecting another candidate through modal actions', () => {
            const [first, second] = (component as any).sortedCandidates();
            expect(first).toBeDefined();
            expect(second).toBeDefined();

            component.toggleCandidate(first);
            component.toggleCandidate(second);
            component.accumulateCandidate(first);
            component.toggleCandidate(second);

            expect(component.addedCandidates().map(c => c.candidateIdentification)).toEqual([
                first.candidateIdentification,
                first.candidateIdentification,
            ]);
        });
    });

    describe('write-in selection', () => {
        it('should toggle duplicate write-ins independently', () => {
            component.addWriteInOption('Jane Doe');
            component.addWriteInOption('Jane Doe');

            component.toggleWriteIn(0, false);

            expect(component.writeInOptions()).toEqual([
                { text: 'Jane Doe', selected: false },
                { text: 'Jane Doe', selected: true },
            ]);
        });

        it('should confirm only selected write-ins including duplicates', () => {
            const close = jest.spyOn(component.activeModal, 'close');
            component.addWriteInOption('Jane Doe');
            component.addWriteInOption('Jane Doe');
            component.toggleWriteIn(1, false);

            component.confirmSelection();

            expect(close).toHaveBeenCalledWith([{ writeIn: 'Jane Doe' }]);
        });

        it('should remove only the targeted duplicate write-in', () => {
            component.addWriteInOption('Alpha');
            component.addWriteInOption('Alpha');
            component.addWriteInOption('Bravo');

            component.removeWriteInOption(1);

            expect(component.writeInOptions()).toEqual([
                { text: 'Alpha', selected: true },
                { text: 'Bravo', selected: true },
            ]);
        });
    });
});
