/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

/* eslint-disable */
export default {
	displayName: 'voter-portal-util-helpers',
	preset: '../../../jest.preset.js',
	testEnvironment: 'jsdom',
	transform: {
		'^.+\\.[tj]s$': ['ts-jest', { tsconfig: '<rootDir>/tsconfig.spec.json' }],
	},
	moduleFileExtensions: ['ts', 'js', 'html'],
	coverageDirectory: '../../../coverage/libs/voter-portal/util-helpers',
};
