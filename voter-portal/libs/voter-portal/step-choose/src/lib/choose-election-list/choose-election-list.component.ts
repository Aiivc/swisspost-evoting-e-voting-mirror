/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgClass } from '@angular/common';
import {
    AfterContentInit,
    ChangeDetectionStrategy,
    Component,
    computed,
    DestroyRef,
    ElementRef,
    inject,
    input,
    output,
    signal,
    viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { ChooseActions, isListPristine } from '@vp/voter-portal-ui-state';
import { FormGroupFrom, ListSelectionMode } from '@vp/voter-portal-util-types';
import {
    ChosenList,
    ElectionInformation,
    EmptyList,
    List,
    TranslatableText,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { startWith } from 'rxjs';
import { ModalListChangeConfirmComponent } from '../modal-list-change-confirm/modal-list-change-confirm.component';
import { ModalListSelectionModeComponent } from '../modal-list-selection-mode/modal-list-selection-mode.component';
import { ModalListComponent } from '../modal-list/modal-list.component';

@Component({
    selector: 'vp-choose-election-list',
    templateUrl: './choose-election-list.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [TranslateTextPipe],
    imports: [AnswerComponent, NgClass, IconComponent, TranslatePipe, TranslateTextPipe],
})
export class ChooseElectionListComponent implements AfterContentInit {
    readonly electionInformation = input.required<ElectionInformation>();
    readonly filledPositionCount = input.required<number>();
    readonly chosenListFormGroup = input.required<FormGroupFrom<ChosenList>>();
    readonly listSelected = output<List | EmptyList>();

    readonly selectedList = signal<List | EmptyList | undefined>(undefined);
    readonly liveAnnouncement = signal('');

    readonly chosenListName = computed((): TranslatableText | undefined => {
        const selectedList = this.selectedList();
        if (!selectedList) return undefined;
        return 'displayListLine1' in selectedList
            ? selectedList.displayListLine1
            : selectedList.listDescription;
    });

    readonly chosenActualList = computed((): List | undefined => {
        const selectedList = this.selectedList();
        return selectedList && 'displayListLine1' in selectedList ? selectedList : undefined;
    });

    private readonly changeListButton = viewChild('changeListButton', {
        read: ElementRef,
    });

    private readonly modalService: NgbModal = inject(NgbModal);
    private readonly destroyRef: DestroyRef = inject(DestroyRef);
    private readonly store = inject(Store);
    private readonly translateService = inject(TranslateService);
    private readonly translateTextPipe = inject(TranslateTextPipe);

    ngAfterContentInit(): void {
        this.restoreDirtyState();
        this.observeChosenListChange();
    }

    selectList(list: List | EmptyList, listSelectionMode?: ListSelectionMode): void {
        const { listIdentification } = this.chosenListFormGroup().controls;
        listIdentification.setValue(list.listIdentification);
        listIdentification.markAsDirty();

        this.store.dispatch(
            ChooseActions.listSelected({ electionInformation: this.electionInformation() }),
        );

        const preserveCandidates = listSelectionMode === ListSelectionMode.ChangeListOnly;
        if (!preserveCandidates) {
            this.listSelected.emit(list);
        }

        this.announceListChange(list, listSelectionMode);
    }

    openListSelectionModal(): void {
        if (this.shouldOpenListSelectionModeModal()) {
            this.openListSelectionModeModal();
            return;
        }

        this.openListModal(undefined);
    }

    private openListSelectionModeModal(): void {
        const modalRef = this.modalService.open(ModalListSelectionModeComponent, {
            centered: true,
            size: 'md',
        });

        const { numberOfMandates, typeOfElection } = this.electionInformation().election;
        modalRef.componentInstance.canAssignEmptyPositions =
            this.filledPositionCount() < numberOfMandates && typeOfElection === 1;

        modalRef.result
            .then((listSelectionMode: ListSelectionMode) => {
                setTimeout(() => this.openListModal(listSelectionMode));
            })
            .catch(() => {
                /* do nothing when modal is dismissed */
            });
    }

    private openListModal(listSelectionMode: ListSelectionMode | undefined): void {
        const modalOptions = {
            fullscreen: 'lg',
            size: 'lg',
            modalDialogClass: 'selection-modal',
        };

        const { componentInstance, result } = this.modalService.open(
            ModalListComponent,
            modalOptions,
        );

        componentInstance.electionInformation = this.electionInformation();
        componentInstance.currentList = this.selectedList();

        result
            .then((newList: List | EmptyList) => {
                const skipConfirmModal = listSelectionMode === ListSelectionMode.ChangeListOnly;
                const showConfirmModal: boolean =
                    !skipConfirmModal &&
                    (this.selectedList() !== undefined || this.filledPositionCount() > 0);

                if (showConfirmModal) {
                    setTimeout(() => this.confirmListChange(newList));
                } else {
                    this.selectList(newList, listSelectionMode);
                    this.focusChangeListButton();
                }
            })
            .catch(() => {
                /* do nothing when modal is dismissed */
            });
    }

    private shouldOpenListSelectionModeModal(): boolean {
        const { minimalCandidateSelectionInList } = this.electionInformation().election;

        // If there is a minimal candidate selection but no candidates are selected,
        // don't show the modal (would allow selecting list without candidates).
        if (minimalCandidateSelectionInList > 0 && this.filledPositionCount() === 0) {
            return false;
        }

        return this.selectedList() !== undefined;
    }

    private confirmListChange(newList: List | EmptyList): void {
        const modalRef = this.modalService.open(ModalListChangeConfirmComponent, {
            centered: true,
            size: 'md',
        });

        const listName =
            'displayListLine1' in newList ? newList.displayListLine1 : newList.listDescription;

        modalRef.componentInstance.listName = listName;

        modalRef.result
            .then((changeConfirmed: boolean) => {
                if (changeConfirmed) {
                    this.selectList(newList);
                }
            })
            .catch(() => {
                /* do nothing when modal is dismissed */
            })
            .finally(() => {
                this.focusChangeListButton();
            });
    }

    private focusChangeListButton(): void {
        setTimeout(() => this.changeListButton()?.nativeElement.focus());
    }

    private restoreDirtyState(): void {
        const isPristine = this.store.selectSignal(isListPristine(this.electionInformation()))();
        if (!isPristine) {
            this.chosenListFormGroup().controls.listIdentification.markAsDirty();
        }
    }

    private observeChosenListChange(): void {
        const { listIdentification } = this.chosenListFormGroup().controls;
        listIdentification.valueChanges
            .pipe(startWith(listIdentification.value), takeUntilDestroyed(this.destroyRef))
            .subscribe(listId => {
                if (
                    listIdentification.pristine &&
                    listId === this.electionInformation().emptyList.listIdentification
                ) {
                    this.selectedList.set(undefined);
                } else {
                    this.syncChosenListFromId(listId);
                }
            });
    }

    private syncChosenListFromId(listId: string | null): void {
        const electionInformation = this.electionInformation();
        if (!listId) {
            this.selectedList.set(undefined);
        } else if (listId === electionInformation.emptyList.listIdentification) {
            this.selectedList.set(electionInformation.emptyList);
        } else {
            this.selectedList.set(
                electionInformation.lists.find(list => list.listIdentification === listId),
            );
        }
    }

    private announceListChange(
        list: List | EmptyList,
        listSelectionMode?: ListSelectionMode,
    ): void {
        const listName = this.translateTextPipe.transform(
            'displayListLine1' in list ? list.displayListLine1 : list.listDescription,
        );
        const messageKey =
            listSelectionMode === ListSelectionMode.ChangeListOnly
                ? 'listandcandidates.liveregion.listchanged.emptypositionsassigned'
                : 'listandcandidates.liveregion.listchanged.candidatesadapted';

        this.announce(this.translateService.instant(messageKey, { listName }));
    }

    private announce(message: string): void {
        this.liveAnnouncement.set('');
        setTimeout(() => this.liveAnnouncement.set(message));
    }
}
