/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

export type CandidateSortMode = 'selection' | 'position' | 'alphabetical';

/**
 * The sort modes that can be turned off for a tenant. The order chosen by the voter ('selection') is always available
 * and is therefore not configurable.
 */
export type OptionalCandidateSortMode = Exclude<CandidateSortMode, 'selection'>;
