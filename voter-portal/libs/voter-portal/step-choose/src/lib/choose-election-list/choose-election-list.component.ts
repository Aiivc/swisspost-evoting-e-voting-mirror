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
	inject,
	input,
	output,
	signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
	ChosenList,
	ElectionInformation,
	EmptyList,
	List,
	TranslatableText,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { startWith } from 'rxjs';
import { filter } from 'rxjs/operators';
import { ModalListComponent } from '../modal-list/modal-list.component';

@Component({
	selector: 'vp-choose-election-list',
	templateUrl: './choose-election-list.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [
		AnswerComponent,
		NgClass,
		IconComponent,
		TranslatePipe,
		TranslateTextPipe,
	],
})
export class ChooseElectionListComponent implements AfterContentInit {
	readonly electionInformation = input.required<ElectionInformation>();
	readonly filledPositionCount = input.required<number>();
	readonly chosenListFormGroup = input.required<FormGroupFrom<ChosenList>>();
	readonly listSelected = output<List | EmptyList>();

	readonly chosenList = signal<List | EmptyList | undefined>(undefined);

	readonly chosenListName = computed((): TranslatableText | undefined => {
		const chosenList = this.chosenList();
		if (!chosenList) return undefined;
		return 'displayListLine1' in chosenList
			? chosenList.displayListLine1
			: chosenList.listDescription;
	});

	readonly chosenActualList = computed((): List | undefined => {
		const chosenList = this.chosenList();
		return chosenList && 'displayListLine1' in chosenList
			? chosenList
			: undefined;
	});

	private readonly modalService: NgbModal = inject(NgbModal);
	private readonly destroyRef: DestroyRef = inject(DestroyRef);
	private readonly confirmationService: ConfirmationService =
		inject(ConfirmationService);

	ngAfterContentInit(): void {
		this.observeChosenListChange();
	}

	selectList(list: List | EmptyList): void {
		this.chosenListFormGroup().controls.listIdentification.setValue(
			list.listIdentification,
		);
		this.listSelected.emit(list);
	}

	openListSelectionModal(): void {
		const modalOptions = {
			fullscreen: 'lg',
			size: 'lg',
			modalDialogClass: 'selection-modal',
		};
		const modalRef = this.modalService.open(ModalListComponent, modalOptions);
		Object.assign(modalRef.componentInstance, {
			lists: this.electionInformation().lists,
			candidates: this.electionInformation().candidates,
			chosenList: this.chosenList(),
			emptyList: this.electionInformation().emptyList,
		});

		modalRef.result
			.then((chosenList: List | EmptyList) => {
				const showConfirmModal: boolean =
					this.chosenList() !== undefined || this.filledPositionCount() > 0;
				if (showConfirmModal) {
					this.confirmListChange(chosenList);
				} else {
					this.selectList(chosenList);
				}
			})
			.catch(() => {
				/* do nothing when modal is dismissed */
			});
	}

	private confirmListChange(newList: List | EmptyList): void {
		const changeModalConfig = {
			content: 'listandcandidates.changelistquestion.text',
			confirmLabel: 'listandcandidates.changelistquestion.yes',
		};

		this.confirmationService
			.confirm(changeModalConfig)
			.pipe(filter((changeConfirmed) => changeConfirmed))
			.subscribe(() => {
				this.selectList(newList);
			});
	}

	private observeChosenListChange(): void {
		const { listIdentification } = this.chosenListFormGroup().controls;
		let isInitialEmission = true;
		listIdentification.valueChanges
			.pipe(
				startWith(listIdentification.value),
				takeUntilDestroyed(this.destroyRef),
			)
			.subscribe((listId) => {
				if (
					isInitialEmission &&
					listId === this.electionInformation().emptyList.listIdentification
				) {
					this.chosenList.set(undefined);
				} else {
					this.syncChosenListFromId(listId);
				}

				isInitialEmission = false;
			});
	}

	private syncChosenListFromId(listId: string | null): void {
		const electionInformation = this.electionInformation();
		if (!listId) {
			this.chosenList.set(undefined);
		} else if (listId === electionInformation.emptyList.listIdentification) {
			this.chosenList.set(electionInformation.emptyList);
		} else {
			this.chosenList.set(
				electionInformation.lists.find(
					(list) => list.listIdentification === listId,
				),
			);
		}
	}
}
