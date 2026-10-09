/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AsyncPipe } from '@angular/common';
import { Component, inject, ChangeDetectionStrategy } from '@angular/core';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { FinalizationCodeComponent } from '@vp/voter-portal-ui-components';
import { getVoteCastInPreviousSession } from '@vp/voter-portal-ui-state';
import { FAQSection } from '@vp/voter-portal-util-types';

@Component({
    selector: 'vp-finalization-page',
    templateUrl: './finalization-page.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [IconComponent, FinalizationCodeComponent, AsyncPipe, TranslatePipe],
})
export class FinalizationPageComponent {
    private readonly store = inject(Store);
    protected readonly FAQSection = FAQSection;

    voteCastInPreviousSession$ = this.store.select(getVoteCastInPreviousSession);
}
