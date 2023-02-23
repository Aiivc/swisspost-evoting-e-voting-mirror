/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { NgZone } from '@angular/core';
import { Self } from '@angular/core';
import { Optional } from '@angular/core';
import { Renderer2 } from '@angular/core';
import { ElementRef } from '@angular/core';
import { PLATFORM_ID } from '@angular/core';
import { Inject } from '@angular/core';
import { Directive } from '@angular/core';
import { NgControl } from '@angular/forms';
import { InputMaskDirective } from '@ngneat/input-mask';

@Directive({
  selector: 'textarea[multilineInput][inputMask]'
})
export class MultilineMaskDirective extends InputMaskDirective {
  constructor(
    @Inject(PLATFORM_ID) platformId: string,
    elementRef: ElementRef,
    renderer: Renderer2,
    @Optional() @Self() ngControl: NgControl | null,
    ngZone: NgZone
  ) {
    super(platformId, elementRef, renderer, ngControl, {inputSelector: 'textarea', isAsync: false}, ngZone);
    this.nativeInputElement = elementRef.nativeElement;
  }
}
