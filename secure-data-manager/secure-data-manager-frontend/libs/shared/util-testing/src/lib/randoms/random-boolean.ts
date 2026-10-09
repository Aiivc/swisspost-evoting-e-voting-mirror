/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { RandomItem } from './random-item';

export function RandomBoolean(): boolean {
    return RandomItem([true, false]);
}
