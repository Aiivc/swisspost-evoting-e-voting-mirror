import nx from '@nx/eslint-plugin';
import baseConfig from './eslint.base.config.mjs';

export default [
    ...baseConfig,
    ...nx.configs['flat/angular'],
    {
        files: ['**/*.ts'],
        rules: {
            // Newly enabled by the angular-eslint recommended preset; not enforced before the upgrade.
            '@angular-eslint/prefer-on-push-component-change-detection': 'off',
            '@angular-eslint/prefer-standalone': 'off',
        },
    },
    {
        files: ['apps/voter-portal/**/*.ts', 'libs/**/*.ts'],
        rules: {
            '@angular-eslint/directive-selector': [
                'error',
                {
                    type: 'attribute',
                    prefix: 'vp',
                    style: 'camelCase',
                },
            ],
            '@angular-eslint/component-selector': [
                'error',
                {
                    type: 'element',
                    prefix: 'vp',
                    style: 'kebab-case',
                },
            ],
        },
    },
    {
        files: ['apps/landing-page/**/*.ts'],
        rules: {
            '@angular-eslint/directive-selector': [
                'error',
                {
                    type: 'attribute',
                    prefix: 'lp',
                    style: 'camelCase',
                },
            ],
            '@angular-eslint/component-selector': [
                'error',
                {
                    type: 'element',
                    prefix: 'lp',
                    style: 'kebab-case',
                },
            ],
        },
    },
    ...nx.configs['flat/angular-template'],
];
