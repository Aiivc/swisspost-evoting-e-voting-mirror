/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

const { preparePropertyLine, validateUISettings, convertToRawSettings } = require('./utils');

describe('preparePropertyLine', () => {
    it('should escape backslashes of a windows path', () => {
        expect(preparePropertyLine('sdm.path.workspace', 'C:\\sdm\\workspace')).toBe(
            'sdm.path.workspace=C:\\\\sdm\\\\workspace\n',
        );
    });

    it('should not allow the injection of an additional property', () => {
        const payload =
            '/workspace\njavax.script.ScriptEngineManager=jdk.nashorn.api.scripting.NashornScriptEngineFactory';

        const line = preparePropertyLine('sdm.path.workspace', payload);

        expect(line).toBe(
            'sdm.path.workspace=/workspace\\njavax.script.ScriptEngineManager=jdk.nashorn.api.scripting.NashornScriptEngineFactory\n',
        );
        expect(line.split('\n').filter(part => part !== '')).toHaveLength(1);
    });

    it('should produce one line per property for a converted settings', () => {
        const rawSettings = convertToRawSettings({
            id: 0,
            mode: 'SETUP',
            electionEventSeed: 'seed\nrole.isSetup=false',
            workspaceFolder: 'C:\\workspace',
            outputFolder: '/export',
            exportPwd: 'pwd',
            verifierDatasetPwd: 'pwd',
            verifierFolder: '/verifier',
            directTrustLocation: '/keystore',
            directTrustPwdLocation: '/password',
            externalConfigurationFolder: '/external',
            printFolder: '/print',
        });

        const properties = rawSettings.properties
            .map(property => preparePropertyLine(property.key, property.value))
            .join('');

        expect(properties.split('\n').filter(part => part !== '')).toHaveLength(
            rawSettings.properties.length,
        );
        expect(properties).toContain('role.isSetup=true\n');
        expect(properties).not.toContain('\nrole.isSetup=false');
    });
});

describe('validateUISettings', () => {
    const validSettings = {
        id: 0,
        mode: 'ONLINE',
        electionEventSeed: 'seed',
        workspaceFolder: 'C:\\workspace',
        proxyConfig: 'http.proxyHost=proxy.example.com\nhttp.proxyPort=8080',
    };

    it('should accept legitimate settings', () => {
        expect(() => validateUISettings(validSettings)).not.toThrow();
    });

    it('should reject a value containing a newline', () => {
        expect(() =>
            validateUISettings({ ...validSettings, workspaceFolder: '/workspace\ninjected=value' }),
        ).toThrow("The settings value of 'workspaceFolder' contains forbidden control characters.");
    });
});
