/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
module.exports = {
    displayName: 'landing-page-data-access',
    preset: '../../../jest.preset.js',
    setupFilesAfterEnv: ['<rootDir>/src/test-setup.ts'],
    coverageDirectory: '../../../coverage/libs/landing-page/data-access',
    transform: {
        [String.raw`^.+\.(ts|mjs|js|html)$`]: [
            'jest-preset-angular',
            {
                tsconfig: '<rootDir>/tsconfig.spec.json',
                stringifyContentPathRegex: '\\.(html|svg)$',
            },
        ],
    },
    transformIgnorePatterns: [String.raw`node_modules/(?!marked/|.*\.mjs|@angular/common)`],
    snapshotSerializers: [
        'jest-preset-angular/build/serializers/no-ng-attributes',
        'jest-preset-angular/build/serializers/ng-snapshot',
        'jest-preset-angular/build/serializers/html-comment',
    ],
};
