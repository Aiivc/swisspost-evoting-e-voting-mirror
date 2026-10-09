/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AfterViewInit, Component, inject, ChangeDetectionStrategy } from '@angular/core';
import {
    NgbAccordionBody,
    NgbAccordionButton,
    NgbAccordionCollapse,
    NgbAccordionDirective,
    NgbAccordionHeader,
    NgbAccordionItem,
    NgbAccordionToggle,
    NgbActiveModal,
    NgbCollapse,
} from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { TranslationListDirective } from '@vp/voter-portal-ui-directives';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import {
    ExtendedAuthenticationFactorType,
    FAQSection,
    FAQSectionContent,
} from '@vp/voter-portal-util-types';
import { RichTextPipe, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { Observable } from 'rxjs';

@Component({
    selector: 'vp-faq',
    templateUrl: './faq-modal.component.html',
    styles: [
        `
            .accordion-button {
                font-weight: normal;
            }
        `,
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        NgbAccordionDirective,
        NgbAccordionItem,
        NgbAccordionHeader,
        NgbAccordionToggle,
        NgbAccordionButton,
        NgbCollapse,
        NgbAccordionCollapse,
        NgbAccordionBody,
        TranslationListDirective,
        TranslatePipe,
        RichTextPipe,
        TranslateTextPipe,
    ],
})
export class FAQModalComponent implements AfterViewInit {
    readonly configuration = inject(ConfigurationService);
    readonly activeModal = inject(NgbActiveModal);

    additionalFAQs$!: Observable<FAQSectionContent[]>;
    activeFAQSection: FAQSection | undefined;

    readonly FAQSection = FAQSection;
    readonly ExtendedFactor = ExtendedAuthenticationFactorType;
    readonly allowedCharacters =
        "ÀÁÂÃÄÅ àáâãäå ÈÉÊË èéêë ÌÍÎÏ ìíîï ÒÓÔÕÖ òóôõö ÙÚÛÜ ùúûü Ææ Çç Œœ Þþ Ññ Øø Šš Ýý Ÿÿ Žž ¢ () ð Ð ß ' , - . /";

    ngAfterViewInit() {
        if (this.activeFAQSection) {
            setTimeout(() => {
                const activeSectionButton = document.querySelector<HTMLButtonElement>(
                    `#${this.activeFAQSection}-header > .accordion-button`,
                );
                activeSectionButton?.focus();
            });
        }
    }
}
