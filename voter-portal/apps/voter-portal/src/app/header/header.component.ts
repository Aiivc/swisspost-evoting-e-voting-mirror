/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { AsyncPipe, UpperCasePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { FaviconService } from '@vp/shared-ui-services';
import { environment } from '@vp/voter-portal-data-access';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import {
	getCurrentLanguage,
	LanguageSelectorActions,
} from '@vp/voter-portal-ui-state';
import { Observable } from 'rxjs';
import { map, tap } from 'rxjs/operators';

@Component({
	selector: 'vp-header',
	templateUrl: './header.component.html',
	imports: [
		RouterLink,
		IconComponent,
		NgbCollapse,
		AsyncPipe,
		UpperCasePipe,
		TranslatePipe,
	],
})
export class HeaderComponent {
	readonly configuration = inject(ConfigurationService);
	private readonly store = inject(Store);
	private readonly translate = inject(TranslateService);
	private readonly faqService = inject(FAQService);
	private readonly route = inject(ActivatedRoute);
	private readonly router = inject(Router);
	private readonly faviconService = inject(FaviconService);

	availableLanguages = environment.availableLanguages;
	currentLang$: Observable<string>;
	skipLink$: Observable<string>;
	isCollapsed = true;

	constructor() {
		const translate = this.translate;

		this.currentLang$ = this.store.select(getCurrentLanguage).pipe(
			map((currentLanguage) =>
				currentLanguage && currentLanguage.trim() !== ''
					? currentLanguage
					: translate.getFallbackLang() || translate.getLangs()[0],
			),
			tap((lang) => translate.reloadLang(lang)),
			tap((lang) => translate.use(lang)),
			tap((lang) => (document.documentElement.lang = lang)),
		);

		if (this.configuration.favicon) {
			this.faviconService.setFavicon(this.configuration.favicon);
		}

		this.skipLink$ = this.route.fragment.pipe(
			map((fragment) =>
				this.router.url.replace(new RegExp(`#${fragment}$`), ''),
			),
		);
	}

	translateApp(lang: string) {
		this.store.dispatch(LanguageSelectorActions.languageSelected({ lang }));
	}

	showFAQ(): void {
		this.faqService.showFAQ();
	}
}
