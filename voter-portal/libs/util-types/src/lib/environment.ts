/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {TranslatableText} from "./texts";

export interface Environment {
	production: boolean;
	voterPortalConfig: string;
	defaultLang: Lowercase<keyof TranslatableText>;
	availableLanguages: Language[];
	progressOverlayCloseDelay: number | Date;
	progressOverlayNavigateDelay: number | Date;
}

export interface Language {
	id: string;
	label: string;
}
