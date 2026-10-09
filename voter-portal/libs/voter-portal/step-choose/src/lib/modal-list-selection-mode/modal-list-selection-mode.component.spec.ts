/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { ListSelectionMode } from '@vp/voter-portal-util-types';
import { MockPipe, MockProvider } from 'ng-mocks';
import { ModalListSelectionModeComponent } from './modal-list-selection-mode.component';

describe('ModalListSelectionModeComponent', () => {
    let component: ModalListSelectionModeComponent;
    let fixture: ComponentFixture<ModalListSelectionModeComponent>;
    let close: jest.Mock<() => void>;
    let dismiss: jest.Mock<() => void>;

    const CHANGE_LIST_AND_CANDIDATES_BUTTON =
        'listandcandidates.listselectionmode.changelistandcandidates.button';
    const ASSIGN_EMPTY_POSITIONS_BUTTON =
        'listandcandidates.listselectionmode.assignemptypositions.button';
    const CHANGE_LIST_ONLY_BUTTON = 'listandcandidates.listselectionmode.changelistonly.button';

    beforeEach(async () => {
        close = jest.fn();
        dismiss = jest.fn();

        await TestBed.configureTestingModule({
            imports: [ModalListSelectionModeComponent],
            providers: [MockProvider(NgbActiveModal, { close, dismiss })],
        })
            .overrideComponent(ModalListSelectionModeComponent, {
                set: {
                    imports: [MockPipe(TranslatePipe, (value: string) => value)],
                },
            })
            .compileComponents();
    });

    function createComponent(canAssignEmptyPositions: boolean): void {
        fixture = TestBed.createComponent(ModalListSelectionModeComponent);
        component = fixture.componentInstance;
        Object.assign(component, { canAssignEmptyPositions });
        fixture.detectChanges();
    }

    function findButton(text: string): HTMLButtonElement | undefined {
        return fixture.debugElement
            .queryAll(By.css('button'))
            .map(button => button.nativeElement as HTMLButtonElement)
            .find(button => button.textContent?.includes(text));
    }

    it('should create', () => {
        createComponent(true);
        expect(component).toBeTruthy();
    });

    it('should close the modal with the passed mode when selectMode is called', () => {
        createComponent(true);

        component.selectMode(ListSelectionMode.ChangeListAndCandidates);

        expect(close).toHaveBeenCalledWith(ListSelectionMode.ChangeListAndCandidates);
    });

    it('should close the modal with ChangeListAndCandidates when the first button is clicked', () => {
        createComponent(true);

        findButton(CHANGE_LIST_AND_CANDIDATES_BUTTON)?.click();

        expect(close).toHaveBeenCalledWith(ListSelectionMode.ChangeListAndCandidates);
    });

    it('should dismiss the modal when the close button is clicked', () => {
        createComponent(true);

        const closeButton = fixture.debugElement.query(By.css('.btn-close'))
            .nativeElement as HTMLButtonElement;
        closeButton.click();

        expect(dismiss).toHaveBeenCalled();
    });

    describe('with empty positions', () => {
        beforeEach(() => createComponent(true));

        it('should show the "assign empty positions" variant', () => {
            expect(findButton(ASSIGN_EMPTY_POSITIONS_BUTTON)).toBeTruthy();
            expect(findButton(CHANGE_LIST_ONLY_BUTTON)).toBeFalsy();
        });

        it('should close the modal with ChangeListOnly when assigning empty positions', () => {
            findButton(ASSIGN_EMPTY_POSITIONS_BUTTON)?.click();

            expect(close).toHaveBeenCalledWith(ListSelectionMode.ChangeListOnly);
        });
    });

    describe('without empty positions', () => {
        beforeEach(() => createComponent(false));

        it('should show the "change list only" variant', () => {
            expect(findButton(CHANGE_LIST_ONLY_BUTTON)).toBeTruthy();
            expect(findButton(ASSIGN_EMPTY_POSITIONS_BUTTON)).toBeFalsy();
        });

        it('should close the modal with ChangeListOnly when changing the list label only', () => {
            findButton(CHANGE_LIST_ONLY_BUTTON)?.click();

            expect(close).toHaveBeenCalledWith(ListSelectionMode.ChangeListOnly);
        });
    });
});
