/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import {
	AfterViewInit,
	Component,
	ElementRef,
	input,
	viewChild,
} from '@angular/core';
import {
	NgbAccordionDirective,
	NgbAccordionModule,
} from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';

type NgClass = string | string[] | Set<string> | { [className: string]: any };

@Component({
	selector: 'vp-accordion',
	imports: [CommonModule, NgbAccordionModule, TranslatePipe],
	templateUrl: './accordion.component.html',
})
export class AccordionComponent implements AfterViewInit {
	readonly accordion = viewChild.required(NgbAccordionDirective);
	readonly accordionElement = viewChild.required(NgbAccordionDirective, {
		read: ElementRef,
	});

	readonly headingLevel = input.required<number>();
	readonly collapsed = input<boolean>(false);
	readonly containerClass = input<NgClass>();
	readonly bodyClass = input<NgClass>();

	private readonly mutationObserver = new MutationObserver(
		this.handleInvalidInput.bind(this),
	);

	ngAfterViewInit(): void {
		this.mutationObserver.observe(this.accordionElement().nativeElement, {
			childList: true,
			subtree: true,
		});
	}

	private handleInvalidInput() {
		if (
			this.accordionElement().nativeElement.querySelector('input.ng-invalid')
		) {
			this.accordion().expandAll();
		}
	}
}
