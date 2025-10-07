/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {TranslatableText} from "e-voting-libraries-ui-kit";
import {ContentElement} from "./content-element";

export type EventElement = { event: EventTypeElement }

export type EventTypeElement =
	| { phaseId: string }
	| { steps: StepEventElement[] };

export type StepEventElement =
	| { title: TranslatableText; contentElements: ContentElement[] }
	| { title: TranslatableText; phaseId: string };

export interface PhaseEventElement {
	id: string;
	level: 1 | 2 | 3 | 4;
	active: boolean;
	state: TranslatableText;
	contentElements?: ContentElement[];
}

export function isStepEventElementWithPhase(stepEventElement: StepEventElement): stepEventElement is { title: TranslatableText; phaseId: string } {
	return 'phaseId' in stepEventElement;
}

export function isEventElementWithSteps(eventElement: EventElement): eventElement is { event: { steps: StepEventElement[] } }  {
	return 'steps' in eventElement.event;
}

export function isEventElementWithPhase(eventElement: EventElement): eventElement is { event: { phaseId: string } } {
	return 'phaseId' in eventElement.event;
}

export function isEventElement(layoutElement: any): layoutElement is EventElement {
	return 'event' in layoutElement;
}