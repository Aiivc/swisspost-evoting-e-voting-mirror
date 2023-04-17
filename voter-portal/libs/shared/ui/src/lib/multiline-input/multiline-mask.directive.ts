/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Directive, ElementRef, Inject, NgZone, Optional, PLATFORM_ID, Renderer2, Self } from '@angular/core';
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
