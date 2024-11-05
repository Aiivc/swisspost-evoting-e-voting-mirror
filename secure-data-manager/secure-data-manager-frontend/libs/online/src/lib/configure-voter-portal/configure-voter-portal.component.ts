/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {TranslateModule} from '@ngx-translate/core';
import {BallotBoxListComponent} from '@sdm/shared-feature-ballot-box-list';
import {WorkflowStateService} from '@sdm/shared-ui-services';
import {VoterPortalSdmConfig, WorkflowStatus, WorkflowStep,} from '@sdm/shared-util-types';
import {filter, mergeMap, take} from 'rxjs';
import {NextButtonComponent, PageActionsComponent} from '@sdm/shared-ui-components';
import {ProgressComponent} from "@sdm/shared-feature-progress";
import {ConfigureVoterPortalService} from "./configure-voter-portal.service";
import {ClipboardModule} from "ngx-clipboard";

@Component({
	selector: 'sdm-configure-voter-portal',
	standalone: true,
	imports: [
		CommonModule,
		FormsModule,
		TranslateModule,
		BallotBoxListComponent,
		PageActionsComponent,
		NextButtonComponent,
		ProgressComponent,
		ClipboardModule,
	],
	templateUrl: './configure-voter-portal.component.html',
})
export class ConfigureVoterPortalComponent {
	voterPortalConfig: VoterPortalSdmConfig = {config: undefined, logo: undefined, favicon: undefined};
	voterPortalUrl: string = '';
	copied: boolean = false;


	constructor(
		private readonly workflowStates: WorkflowStateService,
		private readonly configureVoterPortalService: ConfigureVoterPortalService,
	) {

		// if the voter portal configuration is complete then retrieve the voter portal URL.
		this.workflowStates
			.get(WorkflowStep.ConfigureVoterPortal)
			.pipe(
				filter((state) => state.status === WorkflowStatus.Complete),
				take(1),
				mergeMap(() => this.configureVoterPortalService.getVoterPortalUrl())
			)
			.subscribe((voterPortalUrl) => {
				this.voterPortalUrl = voterPortalUrl;
			});

		this.configureVoterPortalService
			.getConfiguration()
			.subscribe({
				next: value => this.voterPortalConfig = value,
				error: () => {
					// do nothing
				}
			});
	}

	get voterPortalConfigJson() {
		if (this.voterPortalConfig.config == undefined) {
			return undefined
		} else {
			return atob(this.voterPortalConfig.config);
		}
	}

	get isUploadEnabled() {
		return this.voterPortalConfig.config !== undefined &&
			this.voterPortalConfig.favicon !== undefined &&
			this.voterPortalConfig.logo !== undefined;
	}

	get showVoterPortalUrl(): boolean {
		return this.voterPortalUrl !== '';
	}

	uploadVoterPortalConfiguration() {
		if (this.isUploadEnabled) {
			this.configureVoterPortalService.configureVoterPortal(this.voterPortalConfig);
		}
	}

	loadFile(event: Event): Promise<string> {
		const target = event.target as HTMLInputElement;
		return new Promise((resolve, _reject) => {
			if (target.files && target.files.length > 0) {
				const file = target.files[0];
				// Reset the value in case of selecting the same file again (so onChange is triggered).
				target.value = '';

				let fileReader = new FileReader();
				fileReader.readAsArrayBuffer(file);

				fileReader.onload = () => {
					resolve(btoa(String.fromCharCode(...new Uint8Array(fileReader.result as ArrayBuffer))));
				};
			}
		});
	}


	onConfigFileSelected(event: Event) {
		this.loadFile(event).then(arr => this.voterPortalConfig.config = arr);
	}

	onFaviconFileSelected(event: Event) {
		this.loadFile(event).then(arr => this.voterPortalConfig.favicon = arr);
	}

	onLogoFileSelected(event: Event) {
		this.loadFile(event).then(arr => this.voterPortalConfig.logo = arr);
	}

	setCopied(): void {
		this.copied = true;
		setTimeout(() => (this.copied = false), 10000);
	}
}
