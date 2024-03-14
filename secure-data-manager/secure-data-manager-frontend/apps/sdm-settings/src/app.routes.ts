/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import {SdmRoute} from '@sdm/shared-util-types';
import {SelectSettingsComponent} from "@sdm/settings";
import {ManageSettingsComponent} from "../../../libs/settings/src/lib/manage-settings/manage-settings.component";

export const appRoutes: SdmRoute[] = [
	{
		path: 'select-settings',
		component: SelectSettingsComponent,
		title: 'selectSettings.title'
	},
	{
		path: 'manage-settings',
		component: ManageSettingsComponent,
		title: 'manageSettings.title'
	},
	{path: '', redirectTo: 'select-settings', pathMatch: 'full'}
];
