/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { AsyncPipe, UpperCasePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, ElementRef, inject, viewChild } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink } from '@angular/router';
import { NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { Store } from '@ngrx/store';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { FaviconService } from '@vp/shared-ui-services';
import { environment } from '@vp/voter-portal-data-access';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { getCurrentLanguage, LanguageSelectorActions } from '@vp/voter-portal-ui-state';
import { Observable } from 'rxjs';
import { filter, map, startWith, tap } from 'rxjs/operators';

@Component({
    selector: 'vp-header',
    templateUrl: './header.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [RouterLink, IconComponent, NgbCollapse, AsyncPipe, UpperCasePipe, TranslatePipe],
})
export class HeaderComponent {
    private static readonly MOBILE_MAX_WIDTH = 767.98;

    readonly configuration = inject(ConfigurationService);
    readonly navbarNav = viewChild.required('navbarNav', {
        read: ElementRef<HTMLElement>,
    });
    private readonly store = inject(Store);
    private readonly translate = inject(TranslateService);
    private readonly faqService = inject(FAQService);
    private readonly router = inject(Router);
    private readonly faviconService = inject(FaviconService);

    // The header is rendered outside the router outlet, so the skip link must be recomputed on every navigation.
    readonly skipLink = toSignal(
        this.router.events.pipe(
            filter(event => event instanceof NavigationEnd),
            map(() => this.currentPath()),
            startWith(this.currentPath()),
        ),
        { requireSync: true },
    );

    availableLanguages = environment.availableLanguages;
    currentLang$: Observable<string>;
    isCollapsed = true;

    constructor() {
        const translate = this.translate;

        this.currentLang$ = this.store.select(getCurrentLanguage).pipe(
            map(currentLanguage =>
                currentLanguage && currentLanguage.trim() !== ''
                    ? currentLanguage
                    : translate.getFallbackLang() || translate.getLangs()[0],
            ),
            tap(lang => translate.reloadLang(lang)),
            tap(lang => translate.use(lang)),
            tap(lang => (document.documentElement.lang = lang.toLowerCase())),
        );

        if (this.configuration.favicon) {
            this.faviconService.setFavicon(this.configuration.favicon);
        }
    }

    translateApp(lang: string) {
        this.store.dispatch(LanguageSelectorActions.languageSelected({ lang }));
    }

    showFAQ(): void {
        this.faqService.showFAQ();
    }

    toggleNavigation(): void {
        if (!this.isMobileViewport()) {
            this.configuration.setMobileHeaderExpansion(0);
            this.isCollapsed = !this.isCollapsed;
            return;
        }

        const willOpen = this.isCollapsed;

        if (willOpen) {
            this.isCollapsed = false;

            // Read target height after collapse classes are applied.
            requestAnimationFrame(() => {
                this.configuration.setMobileHeaderExpansion(
                    this.navbarNav().nativeElement.scrollHeight,
                );
            });
        } else {
            this.configuration.setMobileHeaderExpansion(0);
            this.isCollapsed = true;
        }
    }

    private currentPath(): string {
        return this.router.url.split('#')[0];
    }

    private isMobileViewport(): boolean {
        return window.innerWidth <= HeaderComponent.MOBILE_MAX_WIDTH;
    }
}
