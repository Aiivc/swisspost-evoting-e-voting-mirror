/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import type {Config} from 'jest';

const config: Config = {
	projects: [
		'apps/landing-page',
		'libs/shared/ui-components',
		'libs/shared/ui-services',
		'libs/landing-page/data-access',
		'libs/landing-page/ui-components',
		'libs/landing-page/util-types',
	]
};
export default config;

