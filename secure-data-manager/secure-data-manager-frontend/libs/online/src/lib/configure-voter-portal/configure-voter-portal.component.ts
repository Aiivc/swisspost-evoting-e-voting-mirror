/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component, inject} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {TranslateModule} from '@ngx-translate/core';
import {WorkflowStateService} from '@sdm/shared-ui-services';
import {VoterPortalConfigStatus, VoterPortalSdmConfig, WorkflowStatus, WorkflowStep,} from '@sdm/shared-util-types';
import {map, switchMap} from 'rxjs';
import {NextButtonComponent, PageActionsComponent, PageTitleComponent} from '@sdm/shared-ui-components';
import {ProgressComponent} from "@sdm/shared-feature-progress";
import {ConfigureVoterPortalService} from "./configure-voter-portal.service";
import {ClipboardModule} from "ngx-clipboard";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

@Component({
	selector: 'sdm-configure-voter-portal',
	standalone: true,
	imports: [
		CommonModule,
		FormsModule,
		TranslateModule,
		PageActionsComponent,
		NextButtonComponent,
		ProgressComponent,
		ClipboardModule,
		PageTitleComponent,
	],
	templateUrl: './configure-voter-portal.component.html',
})
export class ConfigureVoterPortalComponent {
	protected readonly WorkflowStatus = WorkflowStatus;
	voterPortalConfig!: VoterPortalSdmConfig | undefined;
	workflowStepStatus!: WorkflowStatus;
	copied: boolean = false;
	voterPortalConfigStatus = VoterPortalConfigStatus;

	private readonly workflowStates: WorkflowStateService = inject(WorkflowStateService);
	private readonly configureVoterPortalService: ConfigureVoterPortalService = inject(ConfigureVoterPortalService);

	constructor() {
		this.workflowStates
			.get(WorkflowStep.ConfigureVoterPortal)
			.pipe(
				switchMap((state) =>
					this.configureVoterPortalService
						.getConfiguration()
						.pipe(
							map((config) => ({state, config}))
						)
				),
				takeUntilDestroyed()
			)
			.subscribe(({state, config}) => {
				this.voterPortalConfig = config;
				this.workflowStepStatus = state.status;
			});
	}

	fetchConfiguration() {
		this.configureVoterPortalService
			.getConfiguration()
			.subscribe((value) => this.voterPortalConfig = value);
	}

	get voterPortalConfigJson() {
		if (!this.voterPortalConfig?.payload?.config) {
			return undefined
		} else {
			return atob(this.voterPortalConfig.payload.config);
		}
	}

	get isUploadEnabled() {
		// If at least one is not found, then the upload button should be disabled
		if (this.voterPortalConfig?.state?.config === VoterPortalConfigStatus.NotFound ||
			this.voterPortalConfig?.state?.favicon === VoterPortalConfigStatus.NotFound ||
			this.voterPortalConfig?.state?.logo === VoterPortalConfigStatus.NotFound) {
			return false;
		}

		// If at least one is not synchronized, then the upload button should be enabled
		return this.voterPortalConfig?.state?.config === VoterPortalConfigStatus.NotSynchronized ||
			this.voterPortalConfig?.state?.favicon === VoterPortalConfigStatus.NotSynchronized ||
			this.voterPortalConfig?.state?.logo === VoterPortalConfigStatus.NotSynchronized;
	}

	uploadVoterPortalConfiguration() {
		if (this.isUploadEnabled) {
			this.configureVoterPortalService.configureVoterPortal()
		}
	}

	setCopied(): void {
		this.copied = true;
		setTimeout(() => (this.copied = false), 10000);
	}


}
