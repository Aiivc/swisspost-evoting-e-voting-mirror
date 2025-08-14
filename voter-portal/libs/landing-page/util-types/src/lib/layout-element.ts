/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {ContentElement} from "./content-element";
import {EventElement} from "./event-element";

export type LayoutElement =
	| ContentElement
	| EventElement;
