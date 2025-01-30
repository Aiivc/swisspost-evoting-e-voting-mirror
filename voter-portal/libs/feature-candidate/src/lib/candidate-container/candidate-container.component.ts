/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, HostBinding, Input} from '@angular/core';

@Component({
	selector: 'vp-candidate-container',
	templateUrl: './candidate-container.component.html',
	standalone: false
})
export class CandidateContainerComponent {
	@Input({required: true}) isPositionEmpty: boolean | undefined;

	@HostBinding('class')
	get hostClass(): string {
		const baseClass = 'candidate--container card card-body mb-2';

		if (this.isPositionEmpty === undefined) return `${baseClass} border`;
		return `${baseClass} ${this.isPositionEmpty ? 'border-dashed' : 'text-bg-light'}`;
	}
}
