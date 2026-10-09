/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    Component,
    DestroyRef,
    inject,
    input,
    OnChanges,
    SimpleChanges,
    ChangeDetectionStrategy,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Title } from '@angular/platform-browser';
import { ActivatedRouteSnapshot } from '@angular/router';
import { concatLatestFrom } from '@ngrx/operators';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { IconComponent, VotingCardIconName } from '@vp/shared-ui-components';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { VotingStep } from '@vp/voter-portal-util-types';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { Subscription } from 'rxjs';

@Component({
    selector: 'vp-stepper',
    templateUrl: './stepper.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [IconComponent, TranslatePipe, TranslateTextPipe],
})
export class StepperComponent implements OnChanges {
    private readonly translate = inject(TranslateService);
    private readonly titleService = inject(Title);
    private readonly destroyRef = inject(DestroyRef);
    protected readonly configuration = inject(ConfigurationService);

    readonly childRouteSnapshot = input.required<ActivatedRouteSnapshot>();
    steps = Object.values(VotingStep);
    currentStep: string | undefined;
    currentStepIndex: number | undefined;

    votingStepSymbol: { [step in VotingStep]?: VotingCardIconName } = {
        [VotingStep.StartVoting]: 'voting-card-triangle',
        [VotingStep.Verify]: 'voting-card-diamond',
        [VotingStep.Cast]: 'voting-card-pentagon',
        [VotingStep.Confirm]: 'voting-card-star',
    };

    private pageTitleSubscription?: Subscription;

    ngOnChanges(changes: SimpleChanges) {
        const childRouteSnapshot = this?.childRouteSnapshot();
        const currentStep = childRouteSnapshot?.url[0]
            ? childRouteSnapshot?.url[0].path
            : undefined;

        this.setCurrentStep(currentStep);
        this.setPageTitle(currentStep);
        this.setFirstFocus();
    }

    protected readonly VotingStep = VotingStep;

    private setFirstFocus(): void {
        window.requestAnimationFrame(() => {
            const stepper = document.querySelector<HTMLElement>(
                '#voting-progress-stepper [aria-current="step"]',
            );

            if (stepper) {
                stepper.focus();
            }
        });
    }

    private setPageTitle(currentStep: string | undefined) {
        if (!currentStep) return;

        if (this.pageTitleSubscription) this.pageTitleSubscription.unsubscribe();

        this.pageTitleSubscription = this.translate
            .stream(`stepper.${currentStep}`)
            .pipe(
                concatLatestFrom(() => this.translate.get('common.pageTitle')),
                takeUntilDestroyed(this.destroyRef),
            )
            .subscribe(([stepName, pageTitle]) => {
                this.titleService.setTitle(pageTitle + (stepName ? ` - ${stepName}` : ''));
            });
    }

    private setCurrentStep(currentStep: string | undefined) {
        this.currentStep = currentStep;
        this.currentStepIndex = this.steps.findIndex(step => step === currentStep);
    }
}
