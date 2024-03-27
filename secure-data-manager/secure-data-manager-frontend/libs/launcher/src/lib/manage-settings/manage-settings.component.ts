/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators,} from '@angular/forms';
import {Router, RouterLink} from '@angular/router';
import {TranslateModule} from '@ngx-translate/core';

import {Settings} from '@sdm/shared-util-types';

@Component({
	selector: 'sdm-select-settings',
	standalone: true,
	imports: [CommonModule, TranslateModule, RouterLink, ReactiveFormsModule],
	templateUrl: './manage-settings.component.html',
})
export class ManageSettingsComponent implements OnInit {
	settings: Settings | null = null;
	startingSDM = false;
	sdmModes: string[] = ['SETUP', 'ONLINE', 'TALLY'];
	chunkSizes = [
		{value: '100', label: 'normalElectionEvent'},
		{value: '20', label: 'bigElectionEvent'},
	];

	settingsForm: FormGroup<{
		alias: FormControl<string>;
		mode: FormControl<string>;
		onlineHost: FormControl<string>;
		twoWaySSLLocation: FormControl<string>;
		twoWaySSLPwdLocation: FormControl<string>;
		outputFolder: FormControl<string>;
		printFolder: FormControl<string>;
		verifierFolder: FormControl<string>;
		workspaceFolder: FormControl<string>;
		password: FormControl<string>;
		choiceCodeGenerationChunkSize: FormControl<number>;
		directTrustLocation: FormControl<string>;
		directTrustPwdLocation: FormControl<string>;
	}>;

	constructor(
		private readonly router: Router,
		private readonly fb: FormBuilder,
	) {
		this.settingsForm = this.fb.group(
			{
				alias: ['', {validators: [Validators.required]}],
				mode: ['', {validators: [Validators.required]}],
				onlineHost: [''],
				twoWaySSLLocation: [''],
				twoWaySSLPwdLocation: [''],
				workspaceFolder: ['', {validators: [Validators.required]}],
				outputFolder: ['', {validators: [Validators.required]}],
				printFolder: [''],
				verifierFolder: [''],
				password: ['', {validators: [Validators.required]}],
				choiceCodeGenerationChunkSize: [100],
				directTrustLocation: [''],
				directTrustPwdLocation: [''],
			},
			{validators: this.modeValidator},
		);
	}

	get mode(): FormControl<string> {
		return this.settingsForm.controls.mode;
	}

	modeValidator(form: FormGroup) {
		const mode = form.controls['mode'].value;
		const onlineHost = form.controls['onlineHost'].value;
		const directTrustLocation = form.controls['directTrustLocation'].value;
		const directTrustPwdLocation = form.controls['directTrustPwdLocation'].value;
		const choiceCodeGenerationChunkSize = form.controls['choiceCodeGenerationChunkSize'].value;
		const printFolder = form.controls['printFolder'].value;
		const verifierFolder = form.controls['verifierFolder'].value;

		if (mode === 'SETUP') {
			if (!directTrustLocation || directTrustLocation.trim() === '') {
				return {directTrustLocationRequired: true};
			}
			if (!directTrustPwdLocation || directTrustPwdLocation.trim() === '') {
				return {directTrustPwdLocationRequired: true};
			}
			if (!verifierFolder || verifierFolder.trim() === '') {
				return {verifierFolderRequired: true};
			}
			if (!printFolder || printFolder.trim() === '') {
				return {choiceCodeGenerationChunkSizeRequired: true};
			}
			if (!choiceCodeGenerationChunkSize || choiceCodeGenerationChunkSize.trim() === '') {
				return {choiceCodeGenerationChunkSizeRequired: true};
			}
		}

		if (mode === 'ONLINE' && (!onlineHost || onlineHost.trim() === '')) {
			return {onlineHostRequired: true};
		}

		if (mode === 'TALLY') {
			if (!directTrustLocation || directTrustLocation.trim() === '') {
				return {directTrustLocationRequired: true};
			}
			if (!directTrustPwdLocation || directTrustPwdLocation.trim() === '') {
				return {directTrustPwdLocationRequired: true};
			}
			if (!verifierFolder || verifierFolder.trim() === '') {
				return {verifierFolderRequired: true};
			}
		}

		return null;
	}

	ngOnInit(): void {
		this.settings = history.state['settings'];
		this.settingsForm.patchValue({
			alias: this.settings?.alias,
			mode: this.settings?.mode,
			onlineHost: this.settings?.onlineHost,
			workspaceFolder: this.settings?.workspaceFolder,
			outputFolder: this.settings?.outputFolder,
			printFolder: this.settings?.printFolder,
			verifierFolder: this.settings?.verifierFolder,
			password: this.settings?.exportPwd,
			choiceCodeGenerationChunkSize:
			this.settings?.choiceCodeGenerationChunkSize,
			directTrustLocation: this.settings?.directTrustLocation,
			directTrustPwdLocation: this.settings?.directTrustPwdLocation,
			twoWaySSLLocation: this.settings?.twoWaySSLLocation,
			twoWaySSLPwdLocation: this.settings?.twoWaySSLPwdLocation,
		});
	}

	previous() {
		this.router.navigate(['select-settings']);
	}

    startSDM() {
		this.saveSettings(true);
    }

	private delay(ms: number) {
		return new Promise((resolve) => setTimeout(resolve, ms));
    }

    save() {
		this.saveSettings(false);
		(async () => {
			await this.delay(100);
			this.router.navigate(['select-settings']);
		})();
	}

    delete() {
		window.SettingsApi?.deleteSettings(this.settings?.id ?? -1);
		(async () => {
			await this.delay(100);
			this.router.navigate(['select-settings']);
		})();
    }

	private saveSettings(startSDM: boolean) {
		this.startingSDM = true;
		let settings: Settings = {
			id: this.settings?.id ?? -1,
			alias: this.settingsForm.controls['alias'].value,
			workspaceFolder: this.settingsForm.controls['workspaceFolder'].value,
			mode: this.settingsForm.controls['mode'].value,
			onlineHost: this.settingsForm.controls['onlineHost'].value,
			twoWaySSLLocation: this.settingsForm.controls['twoWaySSLLocation'].value,
			twoWaySSLPwdLocation:
			this.settingsForm.controls['twoWaySSLPwdLocation'].value,
			outputFolder: this.settingsForm.controls['outputFolder'].value,
			printFolder: this.settingsForm.controls['printFolder'].value,
			verifierFolder: this.settingsForm.controls['verifierFolder'].value,
			exportPwd: this.settingsForm.controls['password'].value,
			verifierDatasetPwd: this.settingsForm.controls['password'].value,
			databasePwd: this.settingsForm.controls['password'].value,
			choiceCodeGenerationChunkSize:
			this.settingsForm.controls['choiceCodeGenerationChunkSize'].value,
			directTrustLocation:
			this.settingsForm.controls['directTrustLocation'].value,
			directTrustPwdLocation:
			this.settingsForm.controls['directTrustPwdLocation'].value,
		};
		window.SettingsApi?.saveSettings(settings, startSDM);
	}
}
