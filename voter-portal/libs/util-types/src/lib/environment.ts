/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {TranslatableText} from 'electoral-model';

export interface Environment {
	production: boolean;
	defaultLang: Lowercase<keyof TranslatableText>;
	availableLanguages: Language[];
	progressOverlayCloseDelay: number | Date;
	progressOverlayNavigateDelay: number | Date;
}

export interface Language {
	id: string;
	label: string;
}
