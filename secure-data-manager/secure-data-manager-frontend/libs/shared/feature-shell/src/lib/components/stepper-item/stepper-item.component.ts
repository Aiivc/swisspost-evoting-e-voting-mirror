/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {CommonModule} from '@angular/common';
import {Component, DestroyRef, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {ActivatedRouteSnapshot, RouterLink} from '@angular/router';
import {TranslateModule} from '@ngx-translate/core';
import {WorkflowStateService} from '@sdm/shared-ui-services';
import {SdmRoute, WorkflowStatus} from '@sdm/shared-util-types';

@Component({
  selector: 'sdm-stepper-item',
  standalone: true,
  imports: [CommonModule, TranslateModule, RouterLink],
  templateUrl: './stepper-item.component.html',
})
export class StepperItemComponent implements OnInit, OnChanges {
  @Input({ required: true }) activatedRouteSnapshot?: ActivatedRouteSnapshot;
  @Input({ required: true }) route!: SdmRoute;
  @Input({ required: true }) parent!: SdmRoute;

  readonly WorkflowStatus = WorkflowStatus;

  status?: WorkflowStatus;
  isCurrent = false;
  iconClass = '';

  constructor(
    private readonly workflowStates: WorkflowStateService,
    private readonly destroyRef: DestroyRef,
  ) {}

  ngOnInit(): void {
    const step = this.route.data?.workflowStep;
    if (step) {
      this.workflowStates
        .get(step)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe((workflowState) => {
          this.status = workflowState.status;
          this.updateIndicator();
        });
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['activatedRouteSnapshot']) {
      const step = this.route.data?.workflowStep;
      this.isCurrent =
        !!step && this.activatedRouteSnapshot?.data['workflowStep'] === step;
      this.updateIndicator();
    }
  }

  private updateIndicator() {
    this.iconClass = 'bi-';

    if (this.status === WorkflowStatus.Complete) {
      this.iconClass += 'check-';
    }

    this.iconClass += this.isCurrent ? 'circle-fill' : 'circle';
  }
}
