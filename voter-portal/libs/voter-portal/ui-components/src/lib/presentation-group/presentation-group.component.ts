/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
    Component,
    computed,
    inject,
    input,
    TemplateRef,
    viewChild,
    ChangeDetectionStrategy,
} from '@angular/core';
import { ACCORDION_STATE, DynamicHeadingComponent, HEADING_LEVEL } from '@vp/shared-ui-components';
import { PresentationGroup, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { ABSTENTION_INFO } from './abstention-info.token';

@Component({
    selector: 'vp-presentation-group',
    templateUrl: './presentation-group.component.html',
    host: { class: 'presentation-group my-4 my-sm-5' },
    providers: [
        // Content heading level: one deeper than the group title when the group has a title.
        {
            provide: HEADING_LEVEL,
            useFactory: () => {
                const component = inject(PresentationGroupComponent);
                return component.headingLevel + (component.hasTitle() ? 1 : 0);
            },
        },

        // When there is no presentation group title,
        // delegate the abstention info rendering to the nested accordions.
        {
            provide: ABSTENTION_INFO,
            useFactory: () => {
                const component = inject(PresentationGroupComponent);
                return component.hasTitle() || !component.allowsAbstention()
                    ? undefined
                    : component.abstentionInfo();
            },
        },

        // Expose the abstention form control value as a signal for nested accordions.
        {
            provide: ACCORDION_STATE,
            useFactory: () => {
                const component = inject(PresentationGroupComponent);
                return { collapsed: component.collapsed, disabled: component.disabled };
            },
        },
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [TranslateTextPipe, DynamicHeadingComponent, NgTemplateOutlet],
})
export class PresentationGroupComponent {
    // Heading level of this group's own title (inherited from parent).
    readonly headingLevel = inject(HEADING_LEVEL, { skipSelf: true });

    readonly abstentionInfo = viewChild<TemplateRef<void>>('abstentionInfo');

    readonly group = input.required<PresentationGroup>();
    readonly collapsed = input<boolean>();
    readonly disabled = input<boolean>();

    readonly allowsAbstention = computed(() => this.group().abstentionAllowed);

    readonly hasTitle = computed(() => {
        const { votesTexts, electionsTexts, abstentionAllowed } = this.group();

        if (!abstentionAllowed) return false;

        const groupContent = [
            ...votesTexts,
            ...electionsTexts.flatMap(election => election.electionsInformation),
        ];

        return groupContent.length > 1;
    });
}
