/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component, DestroyRef} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {FormsModule} from '@angular/forms';
import {TranslateModule} from '@ngx-translate/core';
import {DropzoneComponent, PageActionsComponent,} from '@sdm/shared-ui-components';
import {RouterLinkNextDirective} from '@sdm/shared-ui-directives';
import {ConfigurationFile} from '@sdm/shared-util-types';
import {UploadPreConfigurationService} from './upload-pre-configuration.service';
import {ProgressComponent} from "@sdm/shared-feature-progress";

@Component({
	selector: 'sdm-election-upload',
	standalone: true,
	imports: [
		CommonModule,
		DropzoneComponent,
		TranslateModule,
		PageActionsComponent,
		FormsModule,
		RouterLinkNextDirective,
		ProgressComponent,
	],
	templateUrl: './upload-pre-configuration.component.html',
})
export class UploadPreConfigurationComponent {
	isParsed = false;
	configurationFilesToUpload: File[] = [];
	parsedConfigurationFile: ConfigurationFile | undefined;

	constructor(
		private readonly uploadPreConfigurationService: UploadPreConfigurationService,
		private readonly destroyRef: DestroyRef,
	) {
	}

	get isUploadDisabled(): boolean {
		return this.configurationFilesToUpload.length < 1;
	}

	get contestAlias(): string {
		if (!this.parsedConfigurationFile) return '';
		return this.parsedConfigurationFile.alias;
	}

	get contestDate(): string {
		if (!this.parsedConfigurationFile) return '';
		return this.parsedConfigurationFile.date;
	}

	get contestDescription(): string {
		if (!this.parsedConfigurationFile) return '';
		return this.parsedConfigurationFile.descriptions['de'];
	}

	parseFile(files: File[]) {
		if (!files.length) {
			this.isParsed = false;
			return;
		}

		this.uploadPreConfigurationService
			.parse(files[0])
			.pipe(takeUntilDestroyed(this.destroyRef))
			.subscribe((configurationFile) => {
				this.parsedConfigurationFile = configurationFile;
				this.isParsed = true;
			});
	}

	upload() {
		if (this.isUploadDisabled) return;
		this.uploadPreConfigurationService.upload(this.configurationFilesToUpload[0],);
	}
}
