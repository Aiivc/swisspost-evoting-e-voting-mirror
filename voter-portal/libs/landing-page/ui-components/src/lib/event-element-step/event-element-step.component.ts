/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {TranslateTextPipe} from "e-voting-libraries-ui-kit";
import {DynamicHeadingComponent} from "@vp/shared-ui-components";
import {EventElementPhaseComponent} from "../event-element-phase/event-element-phase.component";
import {isStepEventElementWithPhase, StepEventElement} from "@vp/landing-page-utils-types";
import {ContentElementComponent, ContentElementContainerComponent} from "@vp/landing-page-ui-components";

@Component({
	selector: 'vp-event-element-step',
	standalone: true,
	imports: [
		TranslateTextPipe,
		ContentElementComponent,
		DynamicHeadingComponent,
		ContentElementContainerComponent,
		EventElementPhaseComponent
	],
	templateUrl: './event-element-step.component.html'
})
export class EventElementStepComponent {
	@Input({ required: true }) index!: number;
	@Input({ required: true }) element!: StepEventElement;
	protected readonly isStepEventElementWithPhase = isStepEventElementWithPhase;
}