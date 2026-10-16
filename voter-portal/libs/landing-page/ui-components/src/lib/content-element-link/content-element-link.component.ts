/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgClass } from '@angular/common';
import { Component, inject, input, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { LangChangeEvent, TranslateService } from '@ngx-translate/core';
import { ButtonItemContentElement } from '@vp/landing-page-utils-types';
import { IconComponent } from '@vp/shared-ui-components';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-content-element-link',
    imports: [NgClass, IconComponent, TranslateTextPipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-link.component.html',
})
export class ContentElementLinkComponent implements OnInit {
    readonly element = input.required<ButtonItemContentElement>();
    readonly primary = input<boolean>(false);
    readonly secondary = input<boolean>(false);
    readonly block = input<boolean>(false);

    private readonly translateService = inject(TranslateService);
    currentLanguage!: string;

    ngOnInit(): void {
        if (!this.element().addLanguageParameter) {
            return;
        }

        if (this.translateService.getCurrentLang() === 'en') {
            this.currentLanguage =
                this.translateService.getFallbackLang() ?? this.translateService.getLangs()[0];
        } else {
            this.currentLanguage =
                (this.translateService.getCurrentLang() ||
                    this.translateService.getFallbackLang()) ??
                this.translateService.getLangs()[0];
        }

        this.translateService.onLangChange.subscribe((event: LangChangeEvent) => {
            this.currentLanguage =
                event.lang === 'en'
                    ? (this.translateService.getFallbackLang() ??
                      this.translateService.getLangs()[0])
                    : event.lang;
        });
    }
}
