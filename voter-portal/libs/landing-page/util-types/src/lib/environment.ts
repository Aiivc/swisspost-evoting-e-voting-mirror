/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

type SupportedLanguage = 'de' | 'fr' | 'it' | 'rm' | 'en';

export interface Environment {
	production: boolean;
	defaultLanguage?: SupportedLanguage;
	availableLanguages?: SupportedLanguage[];
	captcha?: CaptchaConfig
}

interface CaptchaConfig {
	url: string;
	responseParameterName: string;
	siteKey: string;
}