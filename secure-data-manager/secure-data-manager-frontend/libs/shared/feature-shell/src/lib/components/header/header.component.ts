/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import { CommonModule } from '@angular/common';
import { Component, Inject, OnInit } from '@angular/core';
import { NgbDropdownModule, NgbPopover } from '@ng-bootstrap/ng-bootstrap';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { environment } from '@sdm/shared-ui-config';
import { APP_NAME, Locale, VotingServerHealth } from '@sdm/shared-util-types';
import { VotingServerHealthService } from '@sdm/shared-ui-services';
import packageInfo from 'package.json';

const LOCALE_ID = 'sdm.language';

@Component({
  selector: 'sdm-header',
  standalone: true,
  imports: [CommonModule, NgbDropdownModule, TranslateModule, NgbPopover],
  templateUrl: './header.component.html',
})
export class HeaderComponent implements OnInit {
  readonly appLocales = environment.locales;
  readonly remoteServerAvailable = environment.remoteServerAvailable;
  readonly description = packageInfo.description;
  readonly version = packageInfo.version;
  currentLocale!: Locale;
  votingServerConnected: boolean | undefined = undefined;
  votingServerName: string = '';

  constructor(
    @Inject(APP_NAME) public readonly applicationName: string,
    public readonly translate: TranslateService,
    votingServerHealthService: VotingServerHealthService,
  ) {
    if (this.remoteServerAvailable) {
      votingServerHealthService
        .getVotingServerHealth()
        .subscribe((next: VotingServerHealth) => {
          this.votingServerConnected = next.status;
          this.votingServerName = next.serverName;
        });
    }
  }

  private get initialLocale(): Locale {
    const storedLocaleId = localStorage.getItem(LOCALE_ID);
    const storedLocale =
      !!storedLocaleId &&
      this.appLocales.find((locale) => locale.id === storedLocaleId);

    if (storedLocale) return storedLocale;

    const navigatorLocale = this.appLocales.find((locale) =>
      navigator.language.startsWith(locale.id),
    );

    if (navigatorLocale) return navigatorLocale;

    const defaultLocale = this.appLocales.find(
      (locale) => locale.id === this.translate.defaultLang,
    );

    return defaultLocale as Locale;
  }

  ngOnInit() {
    this.setLocale(this.initialLocale);
  }

  setLocale(locale: Locale) {
    this.currentLocale = locale;
    this.translate.use(locale.id);
    document.documentElement.lang = locale.id;
    localStorage.setItem(LOCALE_ID, locale.id);
  }
}
