/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {getJestProjectsAsync} from '@nx/jest';

export default async () => ({
	projects: await getJestProjectsAsync(),
	...(process.env.CI && {maxWorkers: 2}),
});
