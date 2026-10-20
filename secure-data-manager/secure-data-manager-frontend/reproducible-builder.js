/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
const { executeBrowserBuilder } = require('@angular-devkit/build-angular');
const { createBuilder } = require('@angular-devkit/architect');
const { Compilation, sources } = require('webpack');
const { compareModulesByPreOrderIndexOrIdentifier } = require('webpack/lib/util/comparators');
const { assignDeterministicIds, getUsedModuleIdsAndModules } = require('webpack/lib/ids/IdHelpers');

class PathIndependentModuleIdsPlugin {
    apply(compiler) {
        compiler.hooks.compilation.tap(PathIndependentModuleIdsPlugin.name, compilation => {
            compilation.hooks.moduleIds.tap(PathIndependentModuleIdsPlugin.name, () => {
                const chunkGraph = compilation.chunkGraph;
                const requestShortener = compilation.requestShortener;
                const [usedIds, modules] = getUsedModuleIdsAndModules(compilation);
                assignDeterministicIds(
                    modules,
                    module => module.readableIdentifier(requestShortener),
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
                    0,
                );
            });
        });
    }
}

class VarUnificationPlugin {
    apply(compiler) {
        compiler.hooks.thisCompilation.tap(VarUnificationPlugin.name, compilation => {
            compilation.hooks.processAssets.tap(
                {
                    name: VarUnificationPlugin.name,
                    stage: Compilation.PROCESS_ASSETS_STAGE_OPTIMIZE,
                },
                () => {
                    const fileName = 'main.js';
                    const file = compilation.getAsset(fileName);

                    if (file) {
                        const template = file.source.source();
                        let updatedTemplate = template.replace(
                            /MSG_([A-Za-z0-9_]+)NODE_MODULES_([A-Za-z0-9_]+)/g,
                            (_, __, varName) => `MSG_NODE_MODULES_${varName}`,
                        );

                        updatedTemplate = updatedTemplate.replace(
                            /([A-Za-z0-9_]+)_node_modules_([A-Za-z0-9_]+)(__WEBPACK_IMPORTED_MODULE[A-Za-z0-9_]+)/g,
                            (_, __, varName) => `__import_node_modules__${varName}`,
                        );

                        compilation.updateAsset(fileName, new sources.RawSource(updatedTemplate));
                    }
                },
            );
        });
    }
}

function buildCustomWebpackBrowser(options, context) {
    return executeBrowserBuilder(options, context, {
        webpackConfiguration: config =>
            Promise.resolve({
                ...config,
                optimization: { ...config.optimization, moduleIds: false },
                plugins: [
                    ...config.plugins,
                    new PathIndependentModuleIdsPlugin(),
                    new VarUnificationPlugin(),
                ],
            }),
    });
}

exports.default = createBuilder(buildCustomWebpackBrowser);
