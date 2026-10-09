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
            '@angular-eslint/directive-selector': [
                'error',
                {
                    type: 'attribute',
                    prefix: 'voterPortalAngular16',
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
    ...nx.configs['flat/angular-template'],
];
