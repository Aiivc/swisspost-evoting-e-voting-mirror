/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { ElectionInformation, EmptyPosition, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { ChooseElectionEmptyPositionComponent } from './choose-election-empty-position.component';

describe('ChooseElectionEmptyPositionComponent', () => {
    let component: ChooseElectionEmptyPositionComponent;
    let fixture: ComponentFixture<ChooseElectionEmptyPositionComponent>;

    const emptyPosition: EmptyPosition = {
        positionOnList: 1,
        emptyPositionIdentification: 'position-1',
        emptyPositionText: { DE: 'Seat 1' },
    } as EmptyPosition;

    const electionInformation: ElectionInformation = {
        election: {
            numberOfMandates: 3,
        },
    } as ElectionInformation;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ChooseElectionEmptyPositionComponent],
        })
            .overrideComponent(ChooseElectionEmptyPositionComponent, {
                set: {
                    imports: [
                        MockComponent(AnswerComponent),
                        MockPipe(TranslatePipe, (value: string) => value),
                        MockPipe(TranslateTextPipe, () => 'translated'),
                        MockComponent(IconComponent),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ChooseElectionEmptyPositionComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('emptyPosition', emptyPosition);
        fixture.componentRef.setInput('electionInformation', electionInformation);
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should expose position context for accessibility labels', () => {
        expect(component.positionContext()).toEqual({
            positionOnList: 1,
            numberOfMandates: 3,
        });
    });
});
