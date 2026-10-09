/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, Input, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';

@Component({
    selector: 'sdm-policy',
    standalone: true,
    imports: [CommonModule, TranslateModule],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './policy.component.html',
})
export class PolicyComponent {
    @Input({ required: true }) isMet!: boolean;
    @Input({ required: true }) label!: string;
}
