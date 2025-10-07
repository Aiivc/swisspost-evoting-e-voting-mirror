/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, inject, OnInit} from '@angular/core';
import {TenantConfigurationService} from "@vp/landing-page-data-access";
import {HeadingContentElement, LayoutElement} from "@vp/landing-page-utils-types";
import {LayoutElementComponent} from "@vp/landing-page-ui-components";
import {TranslateService} from "@ngx-translate/core";
import {Title} from "@angular/platform-browser";
import {combineLatest, Observable} from "rxjs";
import {AsyncPipe} from "@angular/common";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

@Component({
	selector: 'lp-layout',
	templateUrl: './layout-page.component.html',
	imports: [LayoutElementComponent, AsyncPipe]
})
export class LayoutPageComponent {
	private readonly translate = inject(TranslateService);
	private readonly titleService = inject(Title);
	private readonly configurationService: TenantConfigurationService = inject(TenantConfigurationService);

	layoutConfiguration!: Observable<LayoutElement[]>;

	constructor() {
		this.layoutConfiguration = this.configurationService.getLayoutConfiguration();

		combineLatest([this.translate.onLangChange, this.layoutConfiguration])
			.pipe(
				takeUntilDestroyed(),
			)
			.subscribe(([{lang, translations}, configuration]) => {
				let pageTitle = translations['common.pageTitle'];

				const mainHeadingElement = configuration.find((el): el is { heading: HeadingContentElement } => 'heading' in el && el.heading.level === 1);
				const mainHeadingText = mainHeadingElement?.heading.text;
				if (mainHeadingText && lang.toUpperCase() in mainHeadingText) {
					pageTitle += ` - ${mainHeadingText[lang.toUpperCase() as keyof typeof mainHeadingText]}`;
				}

				this.titleService.setTitle(pageTitle);
			});
	}
}
