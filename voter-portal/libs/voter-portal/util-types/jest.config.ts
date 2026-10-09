/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

/* eslint-disable */
module.exports = {
    displayName: 'voter-portal-util-types',
    preset: '../../../jest.preset.js',
    testEnvironment: 'node',
    transform: {
        '^.+\\.[tj]s$': ['ts-jest', { tsconfig: '<rootDir>/tsconfig.spec.json' }],
    },
    moduleFileExtensions: ['ts', 'js', 'html'],
    coverageDirectory: '../../../coverage/libs/voter-portal/util-types',
};
