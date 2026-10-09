/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
// The Nx preset transform references `ts-jest`, which cannot be installed at the workspace root
// (its `@babel/core` peer range excludes the Babel 8 required by Angular). Each project declares
// its own `jest-preset-angular` transform, so the preset one is dropped.
const { transform, ...nxPreset } = require('@nx/jest/preset').default;

module.exports = { ...nxPreset };
