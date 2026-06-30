/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgClass } from '@angular/common';
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	DestroyRef,
	inject,
	input,
	output,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import {
	ConfirmationModalConfig,
	FormGroupFrom,
} from '@vp/voter-portal-util-types';
import {
	ChosenList,
	ElectionInformation,
	EmptyList,
	List,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { filter } from 'rxjs/operators';
import { ChooseFormService } from '../choose-form.service';
import { ModalListComponent } from '../modal-list/modal-list.component';

@Component({
	selector: 'vp-choose-election-list',
	templateUrl: './choose-election-list.component.html',
	providers: [ChooseFormService],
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
	readonly listSelected = output<List | EmptyList | undefined>();

	chosenList?: List;
	chosenListFormGroup!: FormGroupFrom<ChosenList>;

	private readonly modalService: NgbModal = inject(NgbModal);
	private readonly destroyRef: DestroyRef = inject(DestroyRef);
	private readonly chooseFormService: ChooseFormService =
		inject(ChooseFormService);
	private readonly confirmationService: ConfirmationService =
		inject(ConfirmationService);

	ngAfterContentInit(): void {
		this.chosenListFormGroup = this.chooseFormService.createChosenListFormGroup(
			this.electionInformation(),
		);
		this.observeChosenListChange();
	}

	selectList(list: List | EmptyList): void {
		this.chosenListFormGroup.controls.listIdentification.setValue(
			list.listIdentification,
		);
		this.listSelected.emit(list);
	}

	unselectList(): void {
		this.chosenListFormGroup.reset();
		this.listSelected.emit(undefined);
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
			chosenList: this.chosenList,
			emptyList: this.electionInformation().emptyList,
		});

		modalRef.result
			.then((chosenList: List | EmptyList) => {
				const showConfirmModal: boolean =
					this.chosenList !== undefined || this.filledPositionCount() > 0;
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

	clearList(): void {
		const deletionModalConfig: ConfirmationModalConfig = {
			content: 'listandcandidates.clearlistquestion.text',
			confirmLabel: 'listandcandidates.clearlistquestion.yes',
		};

		this.confirmationService
			.confirm(deletionModalConfig)
			.pipe(filter((deletionConfirmed) => deletionConfirmed))
			.subscribe(() => this.unselectList());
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
		const { listIdentification } = this.chosenListFormGroup.controls;
		listIdentification.valueChanges
			.pipe(takeUntilDestroyed(this.destroyRef))
			.subscribe((listIdentification) => {
				const electionInformation = this.electionInformation();
				if (
					listIdentification ===
					electionInformation.emptyList.listIdentification
				) {
					this.chosenList = undefined;
					return;
				}

				this.chosenList = electionInformation.lists.find(
					(list) => list.listIdentification === listIdentification,
				);
			});
	}
}
