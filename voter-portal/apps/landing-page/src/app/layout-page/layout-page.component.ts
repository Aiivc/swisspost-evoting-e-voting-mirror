/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, inject, OnInit} from '@angular/core';
import {TenantConfigurationService} from "@vp/landing-page-data-access";
import {LayoutElement} from "@vp/landing-page-utils-types";
import {LayoutElementComponent} from "@vp/landing-page-ui-components";

@Component({
	selector: 'lp-layout',
	templateUrl: './layout-page.component.html',
	standalone: true,
	imports: [
		LayoutElementComponent
	]
})
export class LayoutPageComponent implements OnInit {
	configurationService: TenantConfigurationService = inject(TenantConfigurationService);
	layoutConfiguration!: LayoutElement[];

	ngOnInit(): void {
		this.configurationService.getLayoutConfiguration().subscribe(configuration => this.layoutConfiguration = configuration);
	}
}
