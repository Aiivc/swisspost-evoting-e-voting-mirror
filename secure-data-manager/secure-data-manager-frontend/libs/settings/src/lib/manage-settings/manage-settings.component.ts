/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {Router, RouterLink} from '@angular/router';
import {TranslateModule} from '@ngx-translate/core';

import {Settings} from "@sdm/shared-util-types";

@Component({
	selector: 'sdm-select-settings',
	standalone: true,
	imports: [CommonModule, TranslateModule, RouterLink, ReactiveFormsModule],
	templateUrl: './manage-settings.component.html',
})
export class ManageSettingsComponent implements OnInit {
	settings: Settings | null = null;
	sdmModes: string[] = ['SETUP', 'ONLINE', 'TALLY'];
	startingSDM = false;

	settingsForm: FormGroup<{
		alias: FormControl<string>;
		mode: FormControl<string>;
		onlineHost: FormControl<string>;
		twoWaySSLLocation: FormControl<string>;
		twoWaySSLPwdLocation: FormControl<string>;
		outputFolder: FormControl<string>;
		workspaceFolder: FormControl<string>;
		exportPwd: FormControl<string>;
		databasePwd: FormControl<string>;
		verifierDatasetPwd: FormControl<string>;
		choiceCodeGenerationChunkSize: FormControl<number>;
		directTrustLocation: FormControl<string>;
		directTrustPwdLocation: FormControl<string>;
	}>;

	constructor(
		private readonly router: Router,
		private readonly fb: FormBuilder
	) {
		this.settingsForm = this.fb.group(
			{
				alias: ['', {validators: [Validators.required]}],
				mode: ['', {validators: [Validators.required]}],
				onlineHost: [''],
				twoWaySSLLocation: [''],
				twoWaySSLPwdLocation: [''],
				outputFolder: ['', {validators: [Validators.required]}],
				workspaceFolder: ['', {validators: [Validators.required]}],
				exportPwd: ['', {validators: [Validators.required]}],
				verifierDatasetPwd: ['', {validators: [Validators.required]}],
				databasePwd: ['', {validators: [Validators.required]}],
				choiceCodeGenerationChunkSize: [100, {validators: [Validators.required]}],
				directTrustLocation: [''],
				directTrustPwdLocation: ['']
			},
			{validators: this.modeValidator}
		);
	}

	ngOnInit(): void {
		this.settings = history.state['settings'];
		this.settingsForm.patchValue({
			alias: this.settings?.alias,
			mode: this.settings?.mode,
			onlineHost: this.settings?.onlineHost,
			workspaceFolder: this.settings?.workspaceFolder,
			outputFolder: this.settings?.outputFolder,
			exportPwd: this.settings?.exportPwd,
			verifierDatasetPwd: this.settings?.verifierDatasetPwd,
			databasePwd: this.settings?.databasePwd,
			choiceCodeGenerationChunkSize: this.settings?.choiceCodeGenerationChunkSize,
			directTrustLocation: this.settings?.directTrustLocation,
			directTrustPwdLocation: this.settings?.directTrustPwdLocation,
			twoWaySSLLocation: this.settings?.twoWaySSLLocation,
			twoWaySSLPwdLocation: this.settings?.twoWaySSLPwdLocation
		});
	}

	previous() {
		this.router.navigate(['select-settings']);
	}

	startSDM() {
		this.startingSDM = true;
		let settings: Settings = {
			id: this.settings?.id ?? -1,
			alias: this.settingsForm.controls['alias'].value,
			workspaceFolder: this.settingsForm.controls['workspaceFolder'].value,
			mode: this.settingsForm.controls['mode'].value,
			onlineHost: this.settingsForm.controls['onlineHost'].value,
			twoWaySSLLocation: this.settingsForm.controls['twoWaySSLLocation'].value,
			twoWaySSLPwdLocation: this.settingsForm.controls['twoWaySSLPwdLocation'].value,
			outputFolder: this.settingsForm.controls['outputFolder'].value,
			exportPwd: this.settingsForm.controls['exportPwd'].value,
			verifierDatasetPwd: this.settingsForm.controls['verifierDatasetPwd'].value,
			databasePwd: this.settingsForm.controls['databasePwd'].value,
			choiceCodeGenerationChunkSize: this.settingsForm.controls['choiceCodeGenerationChunkSize'].value,
			directTrustLocation: this.settingsForm.controls['directTrustLocation'].value,
			directTrustPwdLocation: this.settingsForm.controls['directTrustPwdLocation'].value
		};
		window.SettingsApi?.saveSettings(settings);
	}

	get mode(): FormControl<string> {
		return this.settingsForm.controls.mode;
	}

	modeValidator(form: FormGroup) {
		const mode = form.controls['mode'].value;
		const onlineHost = form.controls['onlineHost'].value;
		const directTrustLocation = form.controls['directTrustLocation'].value;
		const directTrustPwdLocation = form.controls['directTrustPwdLocation'].value;

		if (mode === 'ONLINE' && (!onlineHost || onlineHost.trim() === '')) {
			return {onlineHostRequired: true};
		}

		if (mode === 'SETUP' || mode === 'TALLY') {
			if (!directTrustLocation || directTrustLocation.trim() === '') {
				return {directTrustLocationRequired: true};
			}
			if (!directTrustPwdLocation || directTrustPwdLocation.trim() === '') {
				return {directTrustPwdLocationRequired: true};
			}
		}

		return null;
	}
}
