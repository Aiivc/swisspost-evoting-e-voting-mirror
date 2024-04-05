/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component} from '@angular/core';
import {FormBuilder, FormsModule, ReactiveFormsModule} from '@angular/forms';
import {TranslateModule, TranslateService} from '@ngx-translate/core';
import {
	PageActionsComponent,
	PolicyComponent,
} from '@sdm/shared-ui-components';
import {RouterLinkNextDirective} from '@sdm/shared-ui-directives';
import {
	AuthorizationSummary,
	BallotBoxCategory,
	BallotSummary,
	ContestSummary,
	ElectionSummary,
	WorkflowStatus,
	WorkflowStep,
} from '@sdm/shared-util-types';
import {NgxMaskDirective} from 'ngx-mask';
import {PreConfigureService} from './pre-configure.service';
import {ProgressComponent} from '@sdm/shared-feature-progress';
import {SummaryService, WorkflowStateService} from '@sdm/shared-ui-services';
import {filter, mergeMap, take} from 'rxjs';
import {MarkdownPipe} from 'ngx-markdown';

@Component({
	selector: 'sdm-preconfigure',
	standalone: true,
	imports: [
		CommonModule,
		ReactiveFormsModule,
		TranslateModule,
		NgxMaskDirective,
		PolicyComponent,
		PageActionsComponent,
		RouterLinkNextDirective,
		ProgressComponent,
		FormsModule,
		MarkdownPipe,
	],
	templateUrl: './pre-configure.component.html',
})
export class PreConfigureComponent {
	contestSummary: ContestSummary | null = null;
	elections: ElectionSummary[] = [];
	ballots: BallotSummary[] = [];
	authorizations: AuthorizationSummary[] = [];
	authorizationsByElectionId = new Map<string, AuthorizationSummary[]>();
	authorizationsByBallotId = new Map<string, AuthorizationSummary[]>();
	isLoadingConfiguration: boolean = false;
	isUploadError: boolean = false;

	isContestConfirmed = false;
	isSummaryValid = false;

	wasPreConfigurationStarted = false;

	constructor(
		private readonly translate: TranslateService,
		private readonly preConfigureService: PreConfigureService,
		private readonly summaryService: SummaryService,
		private readonly fb: FormBuilder,
		private readonly workflowStates: WorkflowStateService,
	) {
		// if the pre-configuration is in progress or complete when the component loads, then retrieve the summary
		this.workflowStates
			.get(WorkflowStep.PreConfigure)
			.pipe(
				take(1),
				filter((state) => state.status === WorkflowStatus.Complete),
				mergeMap(() => this.summaryService.getSummary()),
			)
			.subscribe((contestSummary) => {
				this.setContestSummary(contestSummary);
			});

		// mark the pre-configuration as started as soon as a status in progress or complete is received
		this.workflowStates
			.get(WorkflowStep.PreConfigure)
			.pipe(
				filter((state) => state.status !== WorkflowStatus.Ready),
				take(1),
			)
			.subscribe(() => {
				this.wasPreConfigurationStarted = true;
			});
	}

	get eventName() {
		if (!this.contestSummary) return '';
		return (
			this.contestSummary.contestDescription[this.translate.currentLang] ||
			this.contestSummary.contestDescription[this.translate.defaultLang]
		);
	}

	uploadPreConfigurationFile(e: Event) {
		this.isUploadError = false;
		const {files} = e.target as HTMLInputElement;
		if (!files?.length) return;

		this.isLoadingConfiguration = true;
		this.preConfigureService
      .upload(files[0])
      .subscribe({
        next: (contestSummary) => {
          this.setContestSummary(contestSummary);
        },
        error: () => {
          this.isUploadError = true;
        },
      })
      .add(() => {
        this.isLoadingConfiguration = false;
      });
	}

	authorizationType(authorization: AuthorizationSummary): string {
		return authorization.isTest
			? BallotBoxCategory.Test
			: BallotBoxCategory.Regular;
	}

	cancelPreConfiguration() {
		this.clearContestSummary();

		this.isSummaryValid = false;
		this.isContestConfirmed = false;
	}

	preConfigure() {
		if (!this.isSummaryValid) return;
		this.isContestConfirmed = this.isSummaryValid;
		this.preConfigureService.preConfigureElectionEvent();
	}

	private sortByName(a: AuthorizationSummary, b: AuthorizationSummary): number {
		return a.authorizationName.localeCompare(b.authorizationName);
	}

	private clearContestSummary() {
		this.contestSummary = null;
		this.elections = [];
		this.ballots = [];
		this.authorizations = [];
		this.authorizationsByElectionId.clear();
		this.authorizationsByBallotId.clear();
	}

	private setContestSummary(contestSummary: ContestSummary) {
		this.contestSummary = contestSummary;

		this.elections = this.contestSummary.electionGroups.flatMap(
			(electionGroup) => electionGroup.elections,
		);

		this.ballots = this.contestSummary.votes.flatMap((vote) => vote.ballots);

		this.authorizations = this.contestSummary.authorizations.sort((a, b) =>
			this.sortByName(a, b),
		);

		this.contestSummary.electionGroups.forEach((electionGroup) => {
			const electionGroupAuthorizations = electionGroup.authorizations.sort(
				(a, b) => this.sortByName(a, b),
			);

			electionGroup.elections.forEach((election) => {
				this.authorizationsByElectionId.set(
					election.electionId,
					electionGroupAuthorizations,
				);
			});
		});

		this.contestSummary.votes.forEach((vote) => {
			const voteAuthorizations = vote.authorizations.sort((a, b) =>
				this.sortByName(a, b),
			);

			vote.ballots.forEach((ballot) => {
				this.authorizationsByBallotId.set(ballot.ballotId, voteAuthorizations);
			});
		});
	}
}
