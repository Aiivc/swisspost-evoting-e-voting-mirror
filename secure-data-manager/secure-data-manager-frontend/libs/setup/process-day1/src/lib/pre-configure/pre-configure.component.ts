/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { Component, ElementRef, ViewChild } from '@angular/core';
import {
  FormBuilder,
  FormControl,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import {
  PageActionsComponent,
  PolicyComponent,
} from '@sdm/shared-ui-components';
import {
  RouterLinkNextDirective,
  RouterLinkPreviousDirective,
} from '@sdm/shared-ui-directives';
import {
  ConfigurationXml,
  WorkflowStatus,
  WorkflowStep,
} from '@sdm/shared-util-types';
import { NgxMaskDirective } from 'ngx-mask';
import { PreConfigureService } from './pre-configure.service';
import { SeedValidator } from './seed.validator';
import { ProgressComponent } from '@sdm/shared-feature-progress';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import { filter, map, mergeMap, Observable, take, tap } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
  selector: 'sdm-preconfigure',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    TranslateModule,
    NgxMaskDirective,
    PolicyComponent,
    PageActionsComponent,
    RouterLinkNextDirective,
    ProgressComponent,
    FormsModule,
  ],
  templateUrl: './pre-configure.component.html',
})
export class PreConfigureComponent {
  @ViewChild('encryptionSeedInput')
  encryptionSeedInput?: ElementRef<HTMLInputElement>;

  configurationXml: ConfigurationXml | null = null;
  isLoadingConfigurationXml = false;

  encryptionSeed: string | null = null;
  encryptionSeedControl: FormControl<string>;
  encryptionSeedPolicies = ['prefix', 'date', 'suffix', 'delimiter'];
  wasEncryptionSeedSubmitted = false;

  isSummaryValid = false;
  wasSummaryConfirmed = false;

  wasPreConfigurationStarted = false;

  constructor(
    private readonly preConfigureService: PreConfigureService,
    private readonly fb: FormBuilder,
    private readonly workflowStates: WorkflowStateService,
  ) {
    // create encryption seed control
    this.encryptionSeedControl = this.fb.nonNullable.control('', [
      Validators.required,
      SeedValidator.validate(),
    ]);

    // if the pre-configuration is in progress or complete when the component loads, then retrieve the configuration
    this.workflowStates
      .get(WorkflowStep.PreConfigure)
      .pipe(
        take(1),
        filter((state) => state.status === WorkflowStatus.Complete),
        mergeMap(() => this.preConfigureService.getConfiguration()),
      )
      .subscribe((configuration) => {
        this.configurationXml = configuration;
      });

    // mark the pre-configuration as started as soon as a status in progress or complete is received
    this.workflowStates
      .get(WorkflowStep.PreConfigure)
      .pipe(
        filter((state) => state.status !== WorkflowStatus.Ready),
        take(1),
      )
      .subscribe(() => {
        this.wasPreConfigurationStarted = true;
      });
  }

  uploadPreConfigurationFile(e: Event) {
    const { files } = e.target as HTMLInputElement;
    if (!files?.length) return;

    this.isLoadingConfigurationXml = true;
    this.preConfigureService.upload(files[0]).subscribe((configuration) => {
      this.configurationXml = configuration;
      this.isLoadingConfigurationXml = false;

      setTimeout(() => {
        this.encryptionSeedInput?.nativeElement.focus();
      });
    });
  }

  confirmEncryptionSeed() {
    this.wasEncryptionSeedSubmitted = true;

    if (this.encryptionSeedControl.invalid) return;
    this.encryptionSeed = this.encryptionSeedControl.value;
  }

  hasError(policy: string): boolean {
    const errors = this.encryptionSeedControl.errors;
    if (!errors?.['seed']) return false;

    return errors['seed'][policy];
  }

  inputTransformFn = (value: unknown): string => {
    return typeof value === 'string' ? value.toUpperCase() : String(value);
  };

  outputTransformFn = (value: string | number | null | undefined): string => {
    return value ? String(value).toUpperCase() : '';
  };

  cancelPreConfiguration() {
    this.configurationXml = null;

    this.encryptionSeedControl.reset();
    this.wasEncryptionSeedSubmitted = false;
    this.encryptionSeed = null;

    this.isSummaryValid = false;
    this.wasSummaryConfirmed = false;
  }

  preConfigure() {
    this.wasSummaryConfirmed = true;
    if (!this.encryptionSeed || !this.isSummaryValid) return;

    this.preConfigureService.preConfigureElectionEvent(this.encryptionSeed);
  }
}
