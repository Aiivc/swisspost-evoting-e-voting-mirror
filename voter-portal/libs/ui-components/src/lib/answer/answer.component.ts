/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {AfterContentInit, Component, ElementRef, HostBinding, HostListener, inject, Input} from '@angular/core';

@Component({
	selector: 'vp-answer',
	standalone: false,
	template: `
		<ng-content/>
	`
})
export class AnswerComponent implements AfterContentInit {
	@HostBinding('class.active') @Input() isActive?: boolean;

	formControl: HTMLInputElement | null = null;
	private readonly el = inject(ElementRef);

	ngAfterContentInit() {
		this.formControl = this.el.nativeElement.querySelector('input');
	}

	@HostListener('click')
	handleClick() {
		if (this.formControl) this.formControl.click();
	}
}
