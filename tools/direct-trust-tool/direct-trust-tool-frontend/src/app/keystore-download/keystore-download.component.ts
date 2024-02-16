/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {PhaseService} from "../phase.service";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";

@Component({
  selector: 'app-keystore-download',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './keystore-download.component.html',
  styleUrl: './keystore-download.component.css'
})
export class KeystoreDownloadComponent {


  constructor(public phase: PhaseService) {
  }

  downloadKeystores() {
    this.phase.downloadKeyStores();
  }
}
