/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, Validators } from '@angular/forms';
import { createMask } from '@ngneat/input-mask';
import { Store } from '@ngrx/store';
import { ConfigurationService } from '@swiss-post/shared/configuration';
import { getElectionEventId, getLoading, SharedActions, StartVotingActions } from '@swiss-post/shared/state';
import { CancelState, FAQService, ProcessCancellationService } from '@swiss-post/shared/ui';
import { ErrorStatus, ExtendedFactor, FAQSection } from '@swiss-post/types';
import { Observable } from 'rxjs';

@Component({
  selector: 'swp-start-voting',
  templateUrl: './start-voting.component.html',
  styleUrls: [ './start-voting.component.scss' ],
})
export class StartVotingComponent implements OnInit {
  @ViewChild('startVotingInput') startVotingInput: ElementRef<HTMLInputElement> | null = null;
  readonly ExtendedFactor = ExtendedFactor;
  readonly CancelState = CancelState;
  readonly ErrorMessage = ErrorStatus;
  isLoading$: Observable<boolean> = this.store.select(getLoading);
  electionEventId$: Observable<string | null | undefined> = this.store.select(getElectionEventId);
  voterForm: FormGroup;
  startVotingKeyMask = createMask({
    mask: '**** **** **** **** **** ****',
    parser: (value: string) => value.replace(/[^a-zA-Z0-9]/g, '').toLowerCase(),
  });

  constructor(
    public readonly configuration: ConfigurationService,
    private readonly store: Store,
    private readonly fb: FormBuilder,
    private readonly faqService: FAQService,
    public readonly cancelProcessService: ProcessCancellationService,
  ) {
    this.voterForm = this.fb.group({
      startVotingKey: [ '', [ Validators.required, Validators.pattern(/^[0-9a-zA-Z]{24}$/) ] ],
    });

    if (this.configuration.identification) {
      this.voterForm.addControl('extendedFactor', this.fb.control('', Validators.required));
    }
  }

  get startVotingKey(): FormControl {
    return this.voterForm.get('startVotingKey') as FormControl;
  }

  ngOnInit(): void {
    if (this.cancelProcessService.cancelState !== CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS) {
      this.store.dispatch(SharedActions.serverErrorCleared());
    }
    this.store.dispatch(SharedActions.loggedOut());
  }

  start(): void {
    if (this.voterForm.invalid) {
      this.resetInvalidControls();
      const firstInvalid = document.querySelector<HTMLInputElement>('input.ng-invalid');
      if (firstInvalid) {
        firstInvalid.focus();
      }
      return;
    }

    this.cancelProcessService.reset();
    this.store.dispatch(StartVotingActions.startClicked({ voter: this.voterForm.value }));
  }

  showFAQ(): void {
    this.faqService.showFAQ(FAQSection.WhatIsStartVotingKey);
  }

  private resetInvalidControls() {
    Object.values(this.voterForm.controls)
      .filter(control => control.invalid)
      .forEach(control => control.reset());
  }
}
