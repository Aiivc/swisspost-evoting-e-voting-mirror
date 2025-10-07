/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {HeadingContentElement, LinkContentElement, ParagraphContentElement} from "./content-element";

export interface FooterElement {
	contentElements: FooterContentElement[];
}

export type FooterContentElement =
	| { heading: HeadingContentElement }
	| { paragraph: ParagraphContentElement }
	| { link: LinkContentElement };