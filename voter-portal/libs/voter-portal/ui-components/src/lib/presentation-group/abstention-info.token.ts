/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { InjectionToken, TemplateRef } from '@angular/core';

export const ABSTENTION_INFO = new InjectionToken<TemplateRef<void> | undefined>('ABSTENTION_INFO');
