/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

/* eslint-disable */
export default {
    displayName: 'electron',
    preset: '../jest.preset.js',
    testEnvironment: 'node',
    transform: {
        '^.+\\.[tj]s$': ['ts-jest', { tsconfig: '<rootDir>/tsconfig.spec.json' }],
    },
    moduleFileExtensions: ['ts', 'js'],
    coverageDirectory: '../coverage/electron',
};
