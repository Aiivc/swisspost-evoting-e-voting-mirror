/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {NgClass} from "@angular/common";
import {ActivatedRoute} from "@angular/router";
import {PhaseEventElement} from "@vp/landing-page-utils-types";
import {ContentElementComponent} from "@vp/landing-page-ui-components";
import {TenantConfigurationService} from "@vp/landing-page-data-access";
import {MarkdownPipe, TranslateTextPipe} from "e-voting-libraries-ui-kit";
import {combineLatest, Subject, takeUntil} from "rxjs";
import {Component, inject, Input, OnDestroy, OnInit} from '@angular/core';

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
export class EventElementPhaseComponent implements OnInit, OnDestroy  {
	@Input({ required: true }) phaseId!: string;

	private readonly phaseParamRegex = /^([a-zA-Z0-9_-]{1,20},[1-4])(\|[a-zA-Z0-9_-]{1,20},[1-4])*$/;
	private readonly configurationService: TenantConfigurationService = inject(TenantConfigurationService);
	private readonly route = inject(ActivatedRoute);

	private readonly destroy$ = new Subject<void>();
	protected phases: PhaseEventElement[] = [];

	protected filteredPhases: PhaseEventElement[] | undefined;

	ngOnInit(): void {
		combineLatest([
			this.configurationService.getPhases(),
			this.route.queryParamMap
		])
			.pipe(takeUntil(this.destroy$))
			.subscribe(([phases, params]) => {
				this.phases = phases;
				const phaseParam = params.get('phases');
				this.applyPhaseFiltering(phaseParam);
			});

	}

	ngOnDestroy(): void {
		this.destroy$.next();
		this.destroy$.complete();
	}

	private applyPhaseFiltering(phaseParam: string | null): void {
		if (phaseParam && this.phaseParamRegex.test(phaseParam)) {
			const phaseInfoArray = phaseParam.split("|");

			for (const phaseInfo of phaseInfoArray) {
				const [id, levelStr] = phaseInfo.split(",");
				const level = parseInt(levelStr);

				if (this.phaseId === id) {
					this.filteredPhases = this.phases.filter(phase =>
						phase.id === id && phase.level === level
					);
					return;
				}
			}
		}

		this.filteredPhases = this.phases.filter(phase => phase.id === this.phaseId && phase.active);
	}
}