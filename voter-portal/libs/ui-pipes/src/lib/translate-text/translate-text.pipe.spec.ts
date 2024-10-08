/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import {TranslatableText} from "@vp/util-types";
import {TranslateTextPipe} from "./translate-text.pipe";
import {LangChangeEvent, TranslateService} from "@ngx-translate/core";
import {EventEmitter} from "@angular/core";
import {TestBed} from "@angular/core/testing";
import {MockProvider} from "ng-mocks";
import {environment} from "@vp/data-access";

const translatableText: TranslatableText = {
	DE: 'DE: text',
	FR: 'FR: text',
	IT: 'IT: text',
	RM: 'RM: text',
}

describe('TranslateTextPipe', () => {
	let pipe: TranslateTextPipe;
	let langChangeEmitter: EventEmitter<LangChangeEvent>;

	beforeEach(() => {
		langChangeEmitter = new EventEmitter<LangChangeEvent>();

		TestBed.configureTestingModule({
			providers: [
				TranslateTextPipe,
				MockProvider(TranslateService, {
					onLangChange: langChangeEmitter,
					currentLang: 'fr'
				})
			]
		});

		pipe = TestBed.inject(TranslateTextPipe);
	});

	it('should create an instance', () => {
		expect(pipe).toBeTruthy();
	});

	it('should return the translation for the current language', () => {
		expect(pipe.transform(translatableText)).toBe('FR: text');
	});

	it('should update translation when the language changes', () => {
		langChangeEmitter.emit({ lang: 'de', translations: {} });
		expect(pipe.transform(translatableText)).toBe('DE: text');
	});

	it('should return the translation for the default language if current language is not available', () => {
		environment.defaultLang = 'it';
		langChangeEmitter.emit({ lang: 'es', translations: {} });

		expect(pipe.transform(translatableText)).toBe('IT: text');
	});

	it('should return an empty string if the translation is not available in any language', () => {
		environment.defaultLang = 'pl' as any;
		langChangeEmitter.emit({ lang: 'nl', translations: {} });

		expect(pipe.transform(translatableText)).toBe('');
	});
});

