/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {inject, Pipe, PipeTransform} from '@angular/core';
import {TranslateService} from "@ngx-translate/core";
import {TranslatableText} from "electoral-model";
import {map, startWith} from "rxjs";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {environment} from "@vp/data-access";

@Pipe({
	name: 'translateText',
	pure: false,
	standalone: false
})
export class TranslateTextPipe implements PipeTransform {
	private readonly translate = inject(TranslateService);

	private currentLang!: string;
	private previousTranslation?: { lang: string, value: TranslatableText };

	constructor() {
		this.translate.onLangChange
			.pipe(
				map(langChange => langChange.lang),
				startWith(this.translate.currentLang),
				takeUntilDestroyed()
			)
			.subscribe(currentLang => {
				this.currentLang = currentLang;
			});
	}

	transform(value: TranslatableText): string {
		const currentLang = this.currentLang.toUpperCase();
		if (currentLang in value) return value[currentLang as keyof typeof value];

		const defaultLang = environment.defaultLang.toUpperCase();
		if (defaultLang in value) return value[defaultLang as keyof typeof value];

		return '';
	}
}
