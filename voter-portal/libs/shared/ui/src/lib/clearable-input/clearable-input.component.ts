/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {AfterViewInit, Component, ElementRef, Input, OnDestroy, ViewChild} from '@angular/core';

@Component({
  selector: 'swp-clearable-input',
  templateUrl: './clearable-input.component.html',
  styleUrls: ['./clearable-input.component.scss'],
})
export class ClearableInputComponent implements AfterViewInit, OnDestroy {
  @ViewChild('clearButton') clearButton!: ElementRef<HTMLButtonElement>;
  @Input() buttonLabel = 'common.clear';
  clearableInput: HTMLInputElement | undefined;
  inputSizeObserver = new ResizeObserver(() => this.setButtonPosition());
  inputIsLarge: boolean | undefined;
  inputIsSmall: boolean | undefined;

  constructor(
    private readonly elementRef: ElementRef<HTMLElement>
  ) {
  }

  ngAfterViewInit() {
    const formControls = this.elementRef.nativeElement.querySelectorAll<HTMLInputElement>('.form-control');
    if (formControls.length !== 1) {
      throw new Error('The clearable input component must contain exactly one .form-control');
    }

    setTimeout(() => {
      this.clearableInput = formControls[0];
      this.inputIsLarge = this.clearableInput.classList.contains('form-control-lg');
      this.inputIsSmall = this.clearableInput.classList.contains('form-control-sm');

      this.inputSizeObserver.observe(this.clearableInput);
      this.setButtonPosition();
    });
  }

  ngOnDestroy() {
    if (this.clearableInput) {
      this.inputSizeObserver.unobserve(this.clearableInput);
    }
  }

  clearInput() {
    if (this.clearableInput) {
      this.clearableInput.value = '';
      this.clearableInput.dispatchEvent(new Event('input'));
      this.clearableInput.focus();
    }
  }

  private setButtonPosition() {
    if (this.clearableInput) {
      const inputPaddingRight = window.getComputedStyle(this.clearableInput).paddingRight;
      const buttonPaddingRight = window.getComputedStyle(this.clearButton.nativeElement).paddingRight;
      this.clearButton.nativeElement.style.right = `calc(${inputPaddingRight} - ${buttonPaddingRight})`;
    }
  }
}
