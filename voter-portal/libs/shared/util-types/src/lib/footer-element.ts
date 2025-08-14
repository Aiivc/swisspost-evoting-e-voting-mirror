/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {TranslatableText} from "e-voting-libraries-ui-kit";

export interface FooterElement {
	type: "main" | "secondary";
	link: string;
	text: TranslatableText;
}