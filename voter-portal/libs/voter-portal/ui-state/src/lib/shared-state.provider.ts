/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { EnvironmentProviders, Provider } from '@angular/core';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';
import { provideBackend } from '@vp/voter-portal-data-access';
import { SHARED_FEATURE_KEY } from '@vp/voter-portal-util-types';
import { NavigationEffects } from './effects/navigation.effects';
import { SharedStateEffects } from './effects/shared-state.effects';
import * as fromSharedState from './reducer/shared-state.reducer';

export function provideSharedState(): (Provider | EnvironmentProviders)[] {
    return [
        provideState(SHARED_FEATURE_KEY, fromSharedState.reducer),
        provideEffects(SharedStateEffects, NavigationEffects),
        provideBackend(),
    ];
}
