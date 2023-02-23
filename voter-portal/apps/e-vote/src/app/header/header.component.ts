/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {Store} from '@ngrx/store';
import * as Actions from '@swiss-post/shared/state';
import {getConfig} from '@swiss-post/shared/state';
import {TranslateService} from '@ngx-translate/core';
import {environment} from '@swiss-post/backend';
import {FAQService, PlaceholderService} from '@swiss-post/shared/ui';
import {Observable} from 'rxjs';
import {map, tap} from 'rxjs/operators';
import {ConfigurationService} from "@swiss-post/shared/configuration";
import {IHeaderConfig} from "@swiss-post/types";

@Component({
  selector: 'swp-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.scss'],
})
export class HeaderComponent implements OnInit {
  availableLanguages = environment.availableLanguages;
  currentLang$: Observable<string>;
  logoTitle: string | undefined;
  skipLink$: Observable<string>;
  header: IHeaderConfig | undefined;
  isCollapsed = true;

  constructor(
    private readonly store: Store,
    private readonly translate: TranslateService,
    private readonly faqService: FAQService,
    private readonly placeholders: PlaceholderService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly configurationService: ConfigurationService
  ) {
    this.currentLang$ = this.store
      .select(getConfig)
      .pipe(
        map(config => config?.lang || translate.defaultLang),
        tap(lang => translate.use(lang)),
        tap(lang => document.documentElement.lang = lang)
      );

    this.skipLink$ = this.route.fragment.pipe(
      map(fragment => this.router.url.replace(new RegExp(`#${fragment}$`), ''))
    );

    this.header = this.configurationService.configuration?.header;
  }

  ngOnInit(): void {
    this.translate.onLangChange.subscribe(() =>
      setTimeout(() => this.logoTitle = this.placeholders.currentValue?.logo_title)
    )
  }

  translateApp(lang: string) {
    this.store.dispatch(Actions.setLanguage({lang}));
  }

  showFAQ(): void {
    this.faqService.showFAQ();
  }
}
