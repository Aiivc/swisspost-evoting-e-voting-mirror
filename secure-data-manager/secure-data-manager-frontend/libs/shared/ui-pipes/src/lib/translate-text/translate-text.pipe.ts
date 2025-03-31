/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {inject, Pipe, PipeTransform} from '@angular/core';
import {TranslateService} from "@ngx-translate/core";
import {map, startWith} from "rxjs";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

import {TranslatableText} from "@sdm/shared-util-types";
import {environment} from "@sdm/shared-ui-config";

@Pipe({
	name: 'translateText',
	pure: false,
	standalone: false
})
export class TranslateTextPipe implements PipeTransform {
	private readonly translate = inject(TranslateService);

	private currentLang!: string;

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
