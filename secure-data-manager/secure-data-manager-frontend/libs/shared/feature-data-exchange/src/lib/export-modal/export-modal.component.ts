/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslateModule } from '@ngx-translate/core';
import { ExportInformationComponent } from '../export-information/export-information.component';

@Component({
  selector: 'sdm-export-modal',
  standalone: true,
  imports: [CommonModule, ExportInformationComponent, TranslateModule],
  templateUrl: './export-modal.component.html',
})
export class ExportModalComponent {
  @Input() exchangeIndex = '';
  @Input() isComplete = false;

  constructor(public readonly activeModal: NgbActiveModal) {}
}
