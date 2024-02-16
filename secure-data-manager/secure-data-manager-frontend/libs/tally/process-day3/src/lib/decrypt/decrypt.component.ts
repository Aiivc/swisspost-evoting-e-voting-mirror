/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component, OnInit, TemplateRef} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {ActivatedRoute, Router} from '@angular/router';
import {NgbModal} from '@ng-bootstrap/ng-bootstrap';
import {TranslateModule} from '@ngx-translate/core';
import {BallotBoxListComponent} from '@sdm/shared-feature-ballot-box-list';
import {WorkflowStateService} from '@sdm/shared-ui-services';
import {BallotBox, WorkflowStatus, WorkflowStep} from '@sdm/shared-util-types';
import {concat, map, Observable, startWith, tap} from 'rxjs';
import {filter} from 'rxjs/operators';
import {DecryptService} from './decrypt.service';
import {GenerateTallyFilesService} from "./generate-tally-files.service";
import {RouterLinkNextDirective} from "@sdm/shared-ui-directives";

@Component({
	selector: 'sdm-decrypt',
	standalone: true,
	imports: [CommonModule, TranslateModule, BallotBoxListComponent, RouterLinkNextDirective],
	templateUrl: './decrypt.component.html',
})
export class DecryptComponent implements OnInit {
	readonly WorkflowStatus = WorkflowStatus;
	decryptStatus$: Observable<WorkflowStatus>;
	tallyFilesStatus$: Observable<WorkflowStatus>;
	exportableBallotBoxes = new Set<BallotBox>();
	decryptableBallotBoxes = new Set<BallotBox>();
	selectedBallotBoxes: BallotBox[] = [];
	private ballotBoxById = new Map<BallotBox['id'], BallotBox>();

	constructor(
		private readonly workflowStates: WorkflowStateService,
		private readonly decryptService: DecryptService,
		private readonly generateTallyFilesService: GenerateTallyFilesService,
		private readonly modalService: NgbModal,
		private readonly router: Router,
		private readonly route: ActivatedRoute,
	) {
		this.decryptStatus$ = this.workflowStates.get(WorkflowStep.Decrypt).pipe(
			map((state) => state.status),
			startWith(WorkflowStatus.Ready),
		);
		this.tallyFilesStatus$ = this.workflowStates.get(WorkflowStep.GenerateTallyFiles).pipe(
			map((state) => state.status),
			startWith(WorkflowStatus.Idle),
		);

		const fetchBallotBoxes$ = this.decryptService.getBallotBoxes().pipe(
			tap((ballotBoxes) => {
				this.decryptableBallotBoxes = new Set(ballotBoxes);
				ballotBoxes.forEach((ballotBox) => {
					this.ballotBoxById.set(ballotBox.id, ballotBox);
				});
			}),
		);

		const moveDecryptedBallotBoxes$ = this.workflowStates
			.get(WorkflowStep.DecryptBallotBox)
			.pipe(
				filter((state) => state.status === WorkflowStatus.Complete),
				tap((state) => {
					const ballotBox = this.ballotBoxById.get(state.contextId ?? '');
					if (!ballotBox) return;

					this.decryptableBallotBoxes.delete(ballotBox);
					this.exportableBallotBoxes.add(ballotBox);
				}),
			);

		concat(fetchBallotBoxes$, moveDecryptedBallotBoxes$)
			.pipe(takeUntilDestroyed())
			.subscribe();
	}

	ngOnInit(): void {
		console.log(history.state);
		const passwords: string[] = history.state['passwords'];
		const ballotBoxes: BallotBox[] = history.state['ballotBoxesToDecrypt'];
		console.log(passwords);
		console.log(ballotBoxes);
		if (passwords?.length > 0 && ballotBoxes?.length > 0) {
			this.decryptService.decrypt(ballotBoxes, passwords);
		}
		history.replaceState('passwords', '');
		history.replaceState('ballotBoxesToDecrypt', '');
		console.log(history.state);
	}

	openModal(modalTemplate: TemplateRef<null>) {
		if (this.selectedBallotBoxes.length === 0) return;
		this.modalService
			.open(modalTemplate, {
				ariaLabelledBy: 'confirmation-modal-title',
			})
			.result.then((wasDecryptionConfirmed) => {
			if (!wasDecryptionConfirmed) return;

			this.router.navigate(['./authorise'], {
				relativeTo: this.route,
				state: {ballotBoxesToDecrypt: this.selectedBallotBoxes},
			});
		});
	}

	tally() {
		this.generateTallyFilesService.generateTallyFiles();
	}

	get hasSelection(): boolean {
		return this.selectedBallotBoxes.length > 0;
	}


}
