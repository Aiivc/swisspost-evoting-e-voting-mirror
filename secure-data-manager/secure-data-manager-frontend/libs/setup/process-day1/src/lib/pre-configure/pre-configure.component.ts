/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component, OnInit} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {FormControl, ReactiveFormsModule, Validators} from '@angular/forms';
import {TranslateModule} from '@ngx-translate/core';
import {
	PageActionsComponent,
	PolicyComponent,
} from '@sdm/shared-ui-components';
import {
	RouterLinkNextDirective,
	RouterLinkPreviousDirective,
} from '@sdm/shared-ui-directives';
import {WorkflowStateService} from '@sdm/shared-ui-services';
import {
	ConfigurationXml,
	Contest,
	WorkflowStatus,
	WorkflowStep,
} from '@sdm/shared-util-types';
import {NgxMaskDirective} from 'ngx-mask';
import {map, Observable} from 'rxjs';
import {PreConfigureService} from './pre-configure.service';
import {SeedValidator} from './seed.validator';
import {ProgressComponent} from "@sdm/shared-feature-progress";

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
		RouterLinkPreviousDirective,
		ProgressComponent,
	],
	templateUrl: './pre-configure.component.html',
})
export class PreConfigureComponent implements OnInit {
	configurationXml: ConfigurationXml | undefined;
	encryptionGroupSeed = new FormControl('NE_20231124_TT04', [
		Validators.required,
		SeedValidator.validate(),
	]);
	seedPolicies = ['prefix', 'date', 'suffix', 'delimiter'];

	readonly WorkflowStatus = WorkflowStatus;
	preConfigureStatus$: Observable<WorkflowStatus>;

	constructor(
		private readonly preConfigureService: PreConfigureService,
		private readonly workflowStates: WorkflowStateService,
	) {
		this.preConfigureStatus$ = this.workflowStates
			.get(WorkflowStep.PreConfigure)
			.pipe(
				map((event) => event.status),
				takeUntilDestroyed(),
			);
	}

	private get contest(): Contest | undefined {
		return this.configurationXml?.contest;
	}

	get adminBoardMembers(): string[] {
		return (
			this.contest?.adminBoard?.adminBoardMembers?.adminBoardMemberName ?? []
		);
	}

	get fromDate(): Date | string {
		return this.contest?.evotingFromDate ?? '';
	}

	get toDate(): Date | string {
		return this.contest?.evotingToDate ?? '';
	}

	ngOnInit(): void {
		this.preConfigureService.getConfiguration().subscribe((configuration) => {
			this.configurationXml = configuration;
		});
	}

	preConfigure() {
		if (this.encryptionGroupSeed.value === null) return;

		this.preConfigureService.preConfigureElectionEvent(
			this.encryptionGroupSeed.value,
		);
	}

	hasError(policy: string): boolean {
		const errors = this.encryptionGroupSeed.errors;
		if (!errors) return false;

		return errors['seed'][policy];
	}

	inputTransformFn = (value: unknown): string => {
		return typeof value === 'string' ? value.toUpperCase() : String(value);
	};

	outputTransformFn = (value: string | number | null | undefined): string => {
		return value ? String(value).toUpperCase() : '';
	};
}
