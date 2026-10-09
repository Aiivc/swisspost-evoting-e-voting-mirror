import { FlatCompat } from '@eslint/eslintrc';
import js from '@eslint/js';
import nx from '@nx/eslint-plugin';
import { dirname } from 'path';
import { fileURLToPath } from 'url';

const compat = new FlatCompat({
    baseDirectory: dirname(fileURLToPath(import.meta.url)),
    recommendedConfig: js.configs.recommended,
});

export default [
    ...nx.configs['flat/base'],
    {
        files: ['**/*.ts', '**/*.tsx', '**/*.js', '**/*.jsx'],
        rules: {
            '@nx/enforce-module-boundaries': [
                'error',
                {
                    enforceBuildableLibDependency: true,
                    allow: [],
                    depConstraints: [
                        {
                            sourceTag: 'type:app',
                            onlyDependOnLibsWithTags: [
                                'type:app',
                                'type:step',
                                'type:feature',
                                'type:ui',
                                'type:data-access',
                                'type:util',
                            ],
                        },
                        {
                            sourceTag: 'type:step',
                            onlyDependOnLibsWithTags: [
                                'type:step',
                                'type:feature',
                                'type:ui',
                                'type:util',
                            ],
                        },
                        {
                            sourceTag: 'type:feature',
                            onlyDependOnLibsWithTags: ['type:feature', 'type:ui', 'type:util'],
                        },
                        {
                            sourceTag: 'type:ui',
                            onlyDependOnLibsWithTags: ['type:ui', 'type:data-access', 'type:util'],
                        },
                        {
                            sourceTag: 'type:data-access',
                            onlyDependOnLibsWithTags: ['type:data-access', 'type:util'],
                        },
                        {
                            sourceTag: 'type:util',
                            onlyDependOnLibsWithTags: ['type:util'],
                        },
                    ],
                },
            ],
        },
    },
    ...nx.configs['flat/typescript'],
    ...nx.configs['flat/javascript'],
    ...compat
        .config({
            env: {
                jest: true,
            },
        })
        .map(config => ({
            ...config,
            files: ['**/*.spec.ts', '**/*.spec.tsx', '**/*.spec.js', '**/*.spec.jsx'],
            rules: {
                ...config.rules,
            },
        })),
    {
        files: ['**/*.ts', '**/*.tsx'],
        rules: {
            // Newly enabled by the typescript-eslint v8 recommended set; not enforced before the upgrade.
            '@typescript-eslint/no-empty-object-type': 'off',
            '@typescript-eslint/no-inferrable-types': 'off',
        },
    },
];
