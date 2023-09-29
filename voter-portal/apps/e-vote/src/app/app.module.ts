/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { registerLocaleData } from '@angular/common';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import localeDeCH from '@angular/common/locales/de-CH';
import localeEnGB from '@angular/common/locales/en-GB';
import localeFrCH from '@angular/common/locales/fr-CH';
import localeItCH from '@angular/common/locales/it-CH';
import localeRm from '@angular/common/locales/rm';
import { APP_INITIALIZER, NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import {
  NgbCollapseModule,
  NgbDateAdapter,
  NgbDateParserFormatter,
  NgbDatepickerI18n,
} from '@ng-bootstrap/ng-bootstrap';
import { EffectsModule } from '@ngrx/effects';
import { StoreModule } from '@ngrx/store';
import { StoreDevtoolsModule } from '@ngrx/store-devtools';
import { TranslateCompiler, TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { TranslateHttpLoader } from '@ngx-translate/http-loader';
import { environment } from '@swiss-post/backend';
import { ChooseModule } from '@swiss-post/choose';
import { ConfirmModule } from '@swiss-post/confirm';
import { LegalTermsModule } from '@swiss-post/legal-terms';
import { ReviewSendModule } from '@swiss-post/review-send';
import { ConfigurationService } from '@swiss-post/shared/configuration';
import { SharedIconsModule } from '@swiss-post/shared/icons';
import { metaReducers } from '@swiss-post/shared/state';
import {
  SharedUiModule,
  SwpDateAdapter,
  SwpDateParserFormatter,
  SwpDatepickerI18n,
  SwpTranslateCompiler
} from '@swiss-post/shared/ui';
import { StartVotingModule } from '@swiss-post/start-voting';
import { TranslatePlaceholders } from '@swiss-post/types';
import { VerifyModule } from '@swiss-post/verify';
import { AppRoutingModule } from './app-routing.module';

import { AppComponent } from './app.component';
import { HeaderComponent } from './header/header.component';
import { PageNotFoundComponent } from './page-not-found/page-not-found.component';
import { StepperComponent } from './stepper/stepper.component';

registerLocaleData(localeDeCH, 'de');
registerLocaleData(localeItCH, 'it');
registerLocaleData(localeFrCH, 'fr');
registerLocaleData(localeRm, 'rm');
registerLocaleData(localeEnGB, 'en');

export function HttpLoaderFactory(http: HttpClient) {
  return new TranslateHttpLoader(http, './assets/i18n/', '.json');
}

@NgModule({
  declarations: [
    AppComponent,
    HeaderComponent,
    StepperComponent,
    PageNotFoundComponent,
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    StoreModule.forRoot(
      {},
      {
        metaReducers,
        runtimeChecks: {
          strictActionImmutability: true,
          strictStateImmutability: true,
        },
      }
    ),
    EffectsModule.forRoot([]),
    !environment.production ? StoreDevtoolsModule.instrument() : [],
    HttpClientModule,
    TranslateModule.forRoot({
      defaultLanguage:
        environment.availableLanguages
          .map((l) => l.id)
          .find((l) => navigator.language.includes(l)) || 'de',
      loader: {
        provide: TranslateLoader,
        useFactory: HttpLoaderFactory,
        deps: [ HttpClient ],
      },
      compiler: {
        provide: TranslateCompiler,
        useClass: SwpTranslateCompiler,
        deps: [ ConfigurationService ],
      },
    }),
    SharedUiModule,
    SharedIconsModule,
    LegalTermsModule,
    StartVotingModule,
    ChooseModule,
    ReviewSendModule,
    VerifyModule,
    ConfirmModule,
    NgbCollapseModule,
  ],
  providers: [
    // Dynamic environment configurations
    {
      provide: APP_INITIALIZER,
      useFactory: (configService: ConfigurationService) => () => configService.fetchPortalConfiguration(),
      deps: [ConfigurationService],
      multi: true,
    },
    {provide: NgbDateAdapter, useClass: SwpDateAdapter},
    {provide: NgbDateParserFormatter, useClass: SwpDateParserFormatter},
    {provide: NgbDatepickerI18n, useClass: SwpDatepickerI18n},
  ],
  bootstrap: [AppComponent],
})
export class AppModule {
}
