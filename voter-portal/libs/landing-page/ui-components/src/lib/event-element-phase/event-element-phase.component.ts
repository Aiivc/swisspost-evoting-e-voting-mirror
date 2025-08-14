/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {PhaseEventElement} from "@vp/landing-page-utils-types";
import {Component, inject, Input, OnInit} from '@angular/core';
import {TenantConfigurationService} from "@vp/landing-page-data-access";
import {NgClass} from "@angular/common";
import {ContentElementComponent} from "@vp/landing-page-ui-components";
import {MarkdownPipe, TranslateTextPipe} from "e-voting-libraries-ui-kit";

@Component({
	selector: 'vp-event-element-phase',
	standalone: true,
	imports: [
		NgClass,
		ContentElementComponent,
		TranslateTextPipe,
		MarkdownPipe

	],
	templateUrl: './event-element-phase.component.html'
})
export class EventElementPhaseComponent implements OnInit {
	@Input({ required: true }) phaseId!: string;

	private readonly configurationService: TenantConfigurationService = inject(TenantConfigurationService);
	protected phases: PhaseEventElement[] = [];
	protected filteredPhases: PhaseEventElement[] | undefined;

	constructor() {
		this.configurationService.getPhases().subscribe(phases => this.phases = phases);
	}

	ngOnInit(): void {
		this.filteredPhases = this.phases.filter(phase => phase.id === this.phaseId && phase.active);
	}
}