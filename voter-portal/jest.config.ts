/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
const { getJestProjectsAsync } = require('@nx/jest');

module.exports = async () => ({
    projects: await getJestProjectsAsync(),
    ...(process.env.CI && { maxWorkers: 2, workerIdleMemoryLimit: '2GB' }),
});
