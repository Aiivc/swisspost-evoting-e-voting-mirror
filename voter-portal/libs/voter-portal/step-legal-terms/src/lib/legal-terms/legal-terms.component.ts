/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {
    Component,
    DestroyRef,
    inject,
    OnInit,
    viewChild,
    ChangeDetectionStrategy,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule, NgForm, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Store } from '@ngrx/store';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent, FooterComponentComponent } from '@vp/voter-portal-ui-components';
import { ConfigurationService, ProcessCancellationService } from '@vp/voter-portal-ui-services';
import { getHasAcceptedLegalTerms, LegalTermsActions } from '@vp/voter-portal-ui-state';
import { focusFirstInvalidControl } from '@vp/voter-portal-util-helpers';
import { RichTextPipe, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
    selector: 'vp-legal-terms',
    templateUrl: './legal-terms.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        ReactiveFormsModule,
        FormsModule,
        AnswerComponent,
        FooterComponentComponent,
        IconComponent,
        TranslatePipe,
        RichTextPipe,
        TranslateTextPipe,
    ],
})
export class LegalTermsComponent implements OnInit {
    readonly agreementForm = viewChild.required<NgForm>('agreementForm');
    private readonly route = inject(ActivatedRoute);
    private readonly store = inject(Store);
    private readonly translate = inject(TranslateService);
    private readonly destroyRef = inject(DestroyRef);
    private readonly cancelProcessService = inject(ProcessCancellationService);
    protected readonly configuration = inject(ConfigurationService);

    electionEventId!: string;

    ngOnInit(): void {
        this.electionEventId = this.route.snapshot.paramMap.get('electionEventId') as string;

        this.translate.onLangChange.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
            // reset all checkboxes to be unchecked
            this.agreementForm().reset();
        });
    }

    get agreed(): boolean {
        return !!this.store.selectSignal(getHasAcceptedLegalTerms)();
    }

    agree(): void {
        if (this.agreementForm().invalid) {
            focusFirstInvalidControl();
            return;
        }

        this.cancelProcessService.reset();
        this.store.dispatch(LegalTermsActions.agreeClicked());
    }
}
