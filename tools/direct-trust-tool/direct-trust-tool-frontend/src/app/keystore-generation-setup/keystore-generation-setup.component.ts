/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {AbstractControl, FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators} from "@angular/forms";
import {Router} from "@angular/router";
import {HttpClient} from "@angular/common/http";
import {KeyStoreProperties, PhaseService} from "../phase.service";
import {EvotingComponents} from "../app.module";

@Component({
  selector: 'app-keystore-generation-setup',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './keystore-generation-setup.component.html',
  styleUrl: './keystore-generation-setup.component.css'
})
export class KeystoreGenerationSetup {


  generationForm: FormGroup;
  generationInProgress: boolean = false;


  constructor(private fb: FormBuilder, private router: Router, private http: HttpClient, private phase: PhaseService) {
    const defaultValidDate = new Date();
    defaultValidDate.setFullYear(defaultValidDate.getFullYear() + 4);

    this.generationForm = this.fb.group({
      components: this.fb.group(Object.keys(EvotingComponents)
          .reduce((control, value) => ({...control, [value]: ['']}), {}),
        {validators: requireCheckboxesToBeCheckedValidator()}),
      validUntil: [defaultValidDate.toISOString().substring(0, 10), [Validators.required]],
      commonName: ['', [Validators.required]],
      country: ['', [Validators.required]],
      state: ['', [Validators.required]],
      locality: ['', [Validators.required]],
      organisation: ['', [Validators.required]],
    });
  }

  generateKeystores() {
    const formComponents: FormGroup = this.generationForm.get('components') as FormGroup;
    const selectedComponents: string[] = Object.entries(formComponents.getRawValue())
      .filter((kv) => kv[1] === true)
      .map((kv) => kv[0]);

    let dto = new KeyStoreProperties();
    dto.validUntil = this.generationForm.get('validUntil')?.value
    dto.commonName = this.generationForm.get('commonName')?.value
    dto.country = this.generationForm.get('country')?.value
    dto.state = this.generationForm.get('state')?.value
    dto.locality = this.generationForm.get('locality')?.value
    dto.organisation = this.generationForm.get('organisation')?.value
    dto.wantedComponents = selectedComponents;

    this.phase.generateKeyStore(dto);
    this.generationInProgress = true;
  }

  protected readonly evotingComponent = EvotingComponents;
}

function requireCheckboxesToBeCheckedValidator(minRequired = 1): ValidatorFn {
  return function validate(controlGroup: AbstractControl): ValidationErrors | null {
    const formGroup = <FormGroup>controlGroup;
    let checked = 0;

    Object.keys(formGroup.controls).forEach(key => {
      if (formGroup.controls[key].value) {
        checked++
      }
    });

    if (checked >= minRequired) {
      return null;
    } else {
      return {notEnough: true}
    }
  };
}
