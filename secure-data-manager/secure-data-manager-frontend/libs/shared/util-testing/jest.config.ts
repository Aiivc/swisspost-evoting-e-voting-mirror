/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

/* eslint-disable */
module.exports = {
    displayName: 'shared-util-testing',
    preset: '../../../jest.preset.js',
    testEnvironment: 'jsdom',
    transform: {
        '^.+\\.[tj]s$': ['jest-preset-angular', { tsconfig: '<rootDir>/tsconfig.spec.json' }],
    },
    moduleFileExtensions: ['ts', 'js', 'html'],
    coverageDirectory: '../../../coverage/libs/shared/util-testing',
};
