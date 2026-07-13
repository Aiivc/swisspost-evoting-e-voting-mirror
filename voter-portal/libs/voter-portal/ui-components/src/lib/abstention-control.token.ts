/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { InjectionToken } from '@angular/core';
import { FormControl } from '@angular/forms';

export const ABSTENTION_CONTROL =
	new InjectionToken<FormControl<boolean> | null>('ABSTENTION_CONTROL');
