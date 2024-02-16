/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import {CanActivateFn, Router} from '@angular/router';
import {inject} from '@angular/core';
import {Store} from '@ngrx/store';
import {selectDummyString} from '@sdm/shared-data-dummy';

export const canActivateElectionSelection: CanActivateFn = () => {
	const dummyString = inject(Store).selectSignal(
		selectDummyString,
	);

	if (dummyString() !== null) return true;

	return inject(Router).createUrlTree(['day-1/upload-configuration']);
};
