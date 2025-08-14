/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {TranslatableText} from "e-voting-libraries-ui-kit";
import {BootstrapIconName} from "@vp/shared-ui-components";

export type ContentElement =
	| { heading: HeadingContentElement }
	| { paragraph: ParagraphContentElement }
	| { alert: AlertContentElement }
	| { container: ContainerContentElement }
	| { buttonGrid: ButtonGridContentElement }
	| { button: ButtonItemContentElement }
	| { accordion: AccordionContentElement }
	| { captcha: CaptchaContentElement };

export interface HeadingContentElement {
	level: 1 | 2 | 3 | 4 | 5 | 6;
	text: TranslatableText;
}

export interface ParagraphContentElement {
	text: TranslatableText;
}

export type ButtonGridContentElement =
	| { primary: ButtonItemContentElement; secondary?: ButtonItemContentElement }
	| { primary?: ButtonItemContentElement; secondary: ButtonItemContentElement };

export interface ButtonItemContentElement {
	text: TranslatableText;
	link: string;
	icon?: BootstrapIconName;
	addLanguageParameter?: boolean;
}

export interface AlertContentElement {
	level: "info" | "warning" | "error" | "success";
	contentElements: ContentElement[];
}

export interface ContainerContentElement {
	logo?: string
	contentElements: ContentElement[];
}

export interface AccordionContentElement {
	level: 1 | 2 | 3 | 4 | 5 | 6;
	title: TranslatableText;
	icon: BootstrapIconName;
	contentElements: ContentElement[];
}

export interface CaptchaContentElement {
	url: string;
	captchaResponseParameterName: string;
	instructions: TranslatableText;
	button: ButtonItemContentElement;
}

export function isHeadingContentElement(contentElement: ContentElement): contentElement is { heading: HeadingContentElement } {
	return 'heading' in contentElement;
}

export function isParagraphContentElement(contentElement: ContentElement): contentElement is { paragraph: ParagraphContentElement } {
	return 'paragraph' in contentElement;
}

export function isAlertContentElement(contentElement: ContentElement): contentElement is { alert: AlertContentElement } {
	return 'alert' in contentElement;
}

export function isContainerContentElement(contentElement: ContentElement): contentElement is { container: ContainerContentElement } {
	return 'container' in contentElement;
}

export function isButtonGridContentElement(contentElement: ContentElement): contentElement is { buttonGrid: ButtonGridContentElement } {
	return 'buttonGrid' in contentElement;
}

export function isButtonContentElement(contentElement: ContentElement): contentElement is { button: ButtonItemContentElement } {
	return 'button' in contentElement;
}

export function isAccordionContentElement(contentElement: ContentElement): contentElement is { accordion: AccordionContentElement } {
	return 'accordion' in contentElement;
}

export function isCaptchaContentElement(contentElement: ContentElement): contentElement is { captcha: CaptchaContentElement } {
	return 'captcha' in contentElement;
}

export function isContentElement(layoutElement: any): layoutElement is ContentElement {
	return (
		isHeadingContentElement(layoutElement) ||
		isParagraphContentElement(layoutElement) ||
		isAlertContentElement(layoutElement) ||
		isContainerContentElement(layoutElement) ||
		isButtonGridContentElement(layoutElement) ||
		isButtonContentElement(layoutElement) ||
		isAccordionContentElement(layoutElement) ||
		isCaptchaContentElement(layoutElement)
	);
}