/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { InjectionToken, Signal } from '@angular/core';

export const ACCORDION_STATE = new InjectionToken<{
    disabled: Signal<boolean>;
    collapsed: Signal<boolean>;
}>('ACCORDION_STATE');
