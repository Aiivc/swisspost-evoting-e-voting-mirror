/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, inject, OnInit} from '@angular/core';
import {LandingConfigService} from "@vp/lp-data-access";
import {TranslatePipe} from "@ngx-translate/core";

@Component({
	selector: 'lp-layout',
	templateUrl: './layout.component.html',
	standalone: true,
	imports: [
		TranslatePipe
	]
})
export class LayoutComponent implements OnInit {
	layoutService: LandingConfigService = inject(LandingConfigService);
	layout: string | undefined;
	ngOnInit(): void {
		this.layoutService.getLayout().subscribe(rep => this.layout = rep);
	}
}
