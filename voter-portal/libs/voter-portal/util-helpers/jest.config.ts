/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

/* eslint-disable */
module.exports = {
    displayName: 'voter-portal-util-helpers',
    preset: '../../../jest.preset.js',
    testEnvironment: 'jsdom',
    setupFilesAfterEnv: ['<rootDir>/src/test-setup.ts'],
    transform: {
        '^.+\\.(ts|mjs|js|html)$': ['jest-preset-angular', { tsconfig: '<rootDir>/tsconfig.spec.json', stringifyContentPathRegex: '\\.(html|svg)$' }],
    },
    transformIgnorePatterns: ['node_modules/(?!marked/|.*\\.mjs|@angular/common)'],
    moduleFileExtensions: ['ts', 'js', 'html'],
    coverageDirectory: '../../../coverage/libs/voter-portal/util-helpers',
};
