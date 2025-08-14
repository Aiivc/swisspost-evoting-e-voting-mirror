/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import type {Config} from 'jest';

const config: Config = {
	projects: [
		'libs/shared/ui-components',
		'libs/shared/ui-services',

		'apps/landing-page',
		'libs/landing-page/data-access',
		'libs/landing-page/ui-components',
		'libs/landing-page/util-types',

		'apps/voter-portal',
		'libs/voter-portal/data-access',
		'libs/voter-portal/feature-faq',
		'libs/voter-portal/step-cast',
		'libs/voter-portal/step-choose',
		'libs/voter-portal/step-confirm',
		'libs/voter-portal/step-legal-terms',
		'libs/voter-portal/step-review',
		'libs/voter-portal/step-start-voting',
		'libs/voter-portal/step-verify',
		'libs/voter-portal/ui-components',
		'libs/voter-portal/ui-confirmation',
		'libs/voter-portal/ui-directives',
		'libs/voter-portal/ui-guards',
		'libs/voter-portal/ui-services',
		'libs/voter-portal/ui-state',
		'libs/voter-portal/util-helpers',
		'libs/voter-portal/util-types',
	]
};
export default config;

