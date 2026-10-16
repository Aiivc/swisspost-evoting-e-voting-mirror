/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
const {executeBrowserBuilder} = require('@angular-devkit/build-angular');
const {createBuilder} = require('@angular-devkit/architect');
const {Compilation, sources} = require('webpack');
const {compareModulesByPreOrderIndexOrIdentifier} = require('webpack/lib/util/comparators');
const {assignDeterministicIds, getUsedModuleIdsAndModules} = require('webpack/lib/ids/IdHelpers');

// Reproducible build for the Secure Data Manager frontend.
//
// Angular/webpack bakes the absolute build path into two places, which makes the bundle
// depend on where it is built. This custom builder neutralises both so the output is
// identical regardless of the build directory.

// 1) Webpack assigns deterministic module ids by hashing module.identifier(). For a
//    scope-hoisted (concatenated) module that identifier embeds a hash of the absolute
//    identifiers of every concatenated module, which cannot be made relative afterwards.
//    We re-assign the ids from the build-relative readableIdentifier instead.
class PathIndependentModuleIdsPlugin {
	apply(compiler) {
		compiler.hooks.compilation.tap('PathIndependentModuleIdsPlugin', (compilation) => {
			compilation.hooks.moduleIds.tap('PathIndependentModuleIdsPlugin', () => {
				const chunkGraph = compilation.chunkGraph;
				const requestShortener = compilation.requestShortener;
				const [usedIds, modules] = getUsedModuleIdsAndModules(compilation);
				assignDeterministicIds(
					modules,
					(module) => module.readableIdentifier(requestShortener),
					compareModulesByPreOrderIndexOrIdentifier(compilation.moduleGraph),
					(module, id) => {
						const size = usedIds.size;
						usedIds.add(`${id}`);
						if (size === usedIds.size) {
							return false;
						}
						chunkGraph.setModuleId(module, id);
						return true;
					},
					[10 ** 3],
					10,
					usedIds.size,
					0
				);
			});
		});
	}
}

// 2) The Angular i18n closure-mode message constants are named after the absolute source
//    path (const MSG_<ABSOLUTE_PATH>_NODE_MODULES_...). We strip the path prefix before
//    minification so the generated variable name is build-path independent.
class I18nMessageNamePlugin {
	apply(compiler) {
		compiler.hooks.thisCompilation.tap('I18nMessageNamePlugin', (compilation) => {
			compilation.hooks.processAssets.tap(
				{name: 'I18nMessageNamePlugin', stage: Compilation.PROCESS_ASSETS_STAGE_OPTIMIZE},
				() => {
					const asset = compilation.getAsset('main.js');
					if (!asset) {
						return;
					}
					const original = asset.source.source().toString();
					const updated = original.replace(
						/MSG_([A-Za-z0-9_]+)NODE_MODULES_([A-Za-z0-9_]+)/g,
						(_, _prefix, name) => `MSG_NODE_MODULES_${name}`
					);
					if (updated !== original) {
						compilation.updateAsset('main.js', new sources.RawSource(updated));
					}
				}
			);
		});
	}
}

function buildReproducibleBrowser(options, context) {
	return executeBrowserBuilder(options, context, {
		webpackConfiguration: (config) => {
			config.optimization = config.optimization || {};
			config.optimization.moduleIds = false;
			config.plugins = [
				...(config.plugins || []),
				new PathIndependentModuleIdsPlugin(),
				new I18nMessageNamePlugin(),
			];
			return Promise.resolve(config);
		},
	});
}

exports.default = createBuilder(buildReproducibleBrowser);
