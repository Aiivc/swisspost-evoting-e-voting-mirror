/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {AfterViewInit, Component, ElementRef, Input, ViewChild} from '@angular/core';
import {NgbAccordionDirective, NgbAccordionModule} from "@ng-bootstrap/ng-bootstrap";
import {CommonModule} from "@angular/common";
import {TranslatePipe} from "@ngx-translate/core";

type NgClass = string | string[] | Set<string> | { [className: string]: any };

@Component({
	selector: 'vp-accordion',
	standalone: true,
	imports: [
		CommonModule,
		NgbAccordionModule,
		TranslatePipe
	],
	templateUrl: './accordion.component.html'
})
export class AccordionComponent implements AfterViewInit {
	@ViewChild(NgbAccordionDirective) accordion!: NgbAccordionDirective;
	@ViewChild(NgbAccordionDirective, {read: ElementRef}) accordionElement!: ElementRef<HTMLElement>;

	@Input({ required: true }) headingLevel!: number;
	@Input() collapsed: boolean = false;
	@Input() containerClass?: NgClass;
	@Input() bodyClass?: NgClass;

	private readonly mutationObserver = new MutationObserver(this.handleInvalidInput.bind(this));

	ngAfterViewInit(): void {
		this.mutationObserver.observe(this.accordionElement.nativeElement, {childList: true, subtree: true});
	}

	private handleInvalidInput() {
		if (this.accordionElement.nativeElement.querySelector('input.ng-invalid')) {
			this.accordion.expandAll();
		}
	}
}
