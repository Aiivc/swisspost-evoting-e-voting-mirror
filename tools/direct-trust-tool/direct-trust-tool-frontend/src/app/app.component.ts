/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, OnInit} from '@angular/core';
import {PhaseService} from "./phase.service";
import {Phase} from "./app.module";

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit {

  protected readonly Phase = Phase;

  constructor(protected phase: PhaseService) {
  }

  ngOnInit(): void {
  }

  get keystoreGenerationState() {
    return this.phase.currentPhase === Phase.GENERATE_KEYSTORE ? ActivationState.selected : ActivationState.disabled;
  }

  get publicKeySharingState() {
    return this.phase.currentPhase === Phase.SHARING_PUBLIC_KEYS ? ActivationState.selected : ActivationState.disabled;
  }

  get keystoreDownloadState() {
    return this.phase.currentPhase === Phase.DOWNLOAD_KEYSTORE ? ActivationState.selected : ActivationState.disabled;
  }

  resetData() {
    if (confirm("Are you sure that you want to reset the data? All data will be lost.")) {
      this.phase.reset();
    }
  }
}


enum ActivationState {
  selected = 'active',
  disabled = 'disabled'
}
