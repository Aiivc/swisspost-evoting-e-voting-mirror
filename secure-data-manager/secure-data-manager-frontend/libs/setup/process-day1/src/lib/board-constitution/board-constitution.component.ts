/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { TranslateModule } from '@ngx-translate/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { PasswordCreationComponent } from '@sdm/shared-feature-passwords';
import { Router } from '@angular/router';
import { BoardMember } from '@sdm/shared-util-types';

@Component({
  selector: 'sdm-board-constitution',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    TranslateModule,
    PasswordCreationComponent,
  ],
  templateUrl: './board-constitution.component.html',
})
export class BoardConstitutionComponent {
  boardMembers: BoardMember[];
  passwords?: object;

  constructor(private readonly router: Router) {
    this.boardMembers = [
      {
        id: '658400a35b3bd20df3a5a54e',
        name: 'Burnett Castillo',
      },
      {
        id: '658400a3b3fefa0a7b21a579',
        name: 'Schultz Pope',
      },
      {
        id: '658400a33ac74f33f6601b28',
        name: 'Cline Ortiz',
      },
      {
        id: '658400a33cebe3db6b073139',
        name: 'Stafford Duran',
      },
      {
        id: '658400a3ea2f2bb37416dbf7',
        name: 'Grimes Best',
      },
    ];
  }

  constitute(): void {
    if (!this.passwords) return;

    void this.router.navigate(['setup-1/pre-compute']);
  }
}
