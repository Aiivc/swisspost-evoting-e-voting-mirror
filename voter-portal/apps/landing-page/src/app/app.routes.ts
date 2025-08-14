/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { Route } from '@angular/router';
import {LayoutPageComponent} from "./layout-page/layout-page.component";

export const appRoutes: Route[] = [
	{
		path: '',
		pathMatch: 'full',
		component: LayoutPageComponent
	},
];
