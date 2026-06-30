/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	ElementRef,
	HostListener,
	inject,
	input,
} from '@angular/core';

@Component({
	selector: 'vp-answer',
	template: ` <ng-content /> `,
	changeDetection: ChangeDetectionStrategy.OnPush,
	host: {
		'[class.active]': 'isActive()',
	},
})
export class AnswerComponent implements AfterContentInit {
	readonly isActive = input<boolean>();

	formControl: HTMLInputElement | null = null;
	private readonly el = inject(ElementRef);

	ngAfterContentInit() {
		this.formControl = this.el.nativeElement.querySelector('input');
	}

	@HostListener('click', ['$event'])
	handleClick(e: MouseEvent) {
		if (!this.formControl) return;

		const isFormControl = e.target === this.formControl;

		const labelSelector = `label[for="${this.formControl.id}"]`;
		const isLabel =
			e.target instanceof HTMLElement &&
			e.target.matches(`:is(${labelSelector}, ${labelSelector} *)`);

		this.formControl.focus();
		if (!isFormControl && !isLabel) {
			this.formControl.click();
		}
	}
}
