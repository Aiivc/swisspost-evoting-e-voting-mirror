/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgClass } from '@angular/common';
import { Component, input, ChangeDetectionStrategy } from '@angular/core';
import * as bootstrapIcons from 'bootstrap-icons/font/bootstrap-icons.json';
import votingCardIcons from './voting-card-icons';

export type VotingCardIconName = keyof typeof votingCardIcons;
export type BootstrapIconName = keyof typeof bootstrapIcons;

@Component({
    selector: 'vp-icon',
    templateUrl: './icon.component.html',
    imports: [NgClass],
    changeDetection: ChangeDetectionStrategy.Eager,
    host: {
        '[attr.role]': '"img"',
        '[attr.aria-label]': 'label()',
        '[attr.aria-hidden]': 'label() ? null : "true"',
    },
})
export class IconComponent {
    readonly name = input.required<BootstrapIconName | VotingCardIconName>();
    readonly label = input<string>();

    get isBootstrapIcon(): boolean {
        return Object.keys(bootstrapIcons).includes(this.name());
    }

    get isVotingCardIcon(): boolean {
        return Object.keys(votingCardIcons).includes(this.name());
    }

    get votingCardIconPath(): string {
        return votingCardIcons[this.name() as VotingCardIconName];
    }
}
