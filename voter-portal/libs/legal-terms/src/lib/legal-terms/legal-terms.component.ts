/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { Store } from '@ngrx/store';
import { TranslateService } from '@ngx-translate/core';
import { ConfigurationService } from '@swiss-post/shared/configuration';
import { LegalTermsActions } from '@swiss-post/shared/state';
import { AdditionalLegalTerms, BackendConfig } from '@swiss-post/types';
import { filter, map, Observable, startWith } from "rxjs";

@Component({
  selector: 'swp-legal-terms',
  templateUrl: './legal-terms.component.html',
  styleUrls: [ './legal-terms.component.scss' ],
})
export class LegalTermsComponent implements OnInit {
  private readonly libPath = 'crypto.ov-api.min.js';
  electionEventId!: string;
  additionalLegalTerms$!: Observable<string[]>;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly store: Store,
    private readonly configuration: ConfigurationService,
    private readonly translate: TranslateService
  ) {
  }

  ngOnInit(): void {
    this.electionEventId = this.route.snapshot.paramMap.get(
      'electionEventId',
    ) as string;

    this.additionalLegalTerms$ = this.translate.onLangChange.pipe(
      startWith({ lang: this.translate.currentLang }),
      map(({ lang }) => {
        const { additionalLegalTerms } = this.configuration;
        return additionalLegalTerms && additionalLegalTerms[lang as keyof AdditionalLegalTerms];
      }),
      filter((additionalLegalTerms): additionalLegalTerms is string[] => !!additionalLegalTerms),
    );
  }

  agree(): void {
    const config: BackendConfig = {
      lib: this.libPath,
      lang: this.translate.currentLang,
      electionEventId: this.electionEventId,
    };

    this.store.dispatch(LegalTermsActions.agreeClicked({ config }));
  }
}
