/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';
import {EventElement, isEventElementWithPhase, isEventElementWithSteps} from "@vp/landing-page-utils-types";
import {EventElementStepComponent} from "../event-element-step/event-element-step.component";
import {EventElementPhaseComponent} from "../event-element-phase/event-element-phase.component";
import {ContentElementContainerComponent} from "@vp/landing-page-ui-components";

@Component({
	selector: 'vp-event-element',
	standalone: true,
	imports: [
		EventElementStepComponent,
		EventElementPhaseComponent,
		ContentElementContainerComponent
	],
	templateUrl: './event-element.component.html'
})
export class EventElementComponent {
	@Input({ required: true }) eventElement!: EventElement;
	protected readonly isEventElementWithSteps = isEventElementWithSteps;
	protected readonly isEventElementWithPhase = isEventElementWithPhase;
}