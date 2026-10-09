/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
const fs = require('fs');
const path = require('path');
const { contextBridge, ipcRenderer } = require('electron');
const { join } = require('path');
const {
    convertToRawSettings,
    convertToUISettings,
    getModeConfig,
    preparePropertyLine,
    validateUISettings,
} = require('./utils');

// Read the settings.json file.
function readRawSettingsJson() {
    const file = path.join(__dirname, './settings.json');
    const rawSettings = fs.readFileSync(file, 'utf8');
    return JSON.parse(rawSettings);
}

/**
 * Provides a list of Settings from the settings.json file.
 * @returns {Settings[]}
 */
function getUISettingsList() {
    const rawSettingsList = readRawSettingsJson();
    const settingsList = [];

    for (let index in rawSettingsList) {
        const uiSettings = convertToUISettings(rawSettingsList[index]);
        const enhancedUiSettings = addElectionEventInfo(uiSettings);
        settingsList.push(enhancedUiSettings);
    }

    return settingsList;
}

// Add election event info to the UI settings.
function addElectionEventInfo(settings) {
    const sdmWorkspacePath = settings.workspaceFolder;
    const electionEventIdDirectoriesNames = fs
        .readdirSync(sdmWorkspacePath)
        .filter(dir => dir.length === 32 && /^[A-Za-z0-9]+$/.test(dir));

    if (electionEventIdDirectoriesNames.length === 0) {
        return settings;
    }

    if (electionEventIdDirectoriesNames.length > 1) {
        console.warn('More than one election event directory found. Using the first one.');
    }

    const filePath = path.join(
        sdmWorkspacePath,
        electionEventIdDirectoriesNames[0],
        '/electionEventContextPayload.json',
    );
    try {
        const data = fs.readFileSync(filePath, 'utf-8');
        const json = JSON.parse(data);

        if (settings.electionEventSeed === json.seed) {
            settings.electionEventDescription = json.electionEventContext.electionEventDescription;
            settings.electionEventId = json.electionEventContext.electionEventId;
            return settings;
        }
    } catch (err) {
        if (err.code === 'ENOENT') {
            console.error(`The file ${filePath} does not exist.`);
        } else {
            console.error('An error occurred:', err);
        }
    }
    return settings;
}

// Save UI settings to file based on the id. Start the SDM backend if startSDM is true.
function saveUISettings(UISettings, startSDM) {
    validateUISettings(UISettings);
    const convertedRawSettings = convertToRawSettings(UISettings);

    const rawSettingsList = readRawSettingsJson();
    // If id is not set, set it to the next available id
    if (UISettings.id === -1) {
        convertedRawSettings.id = rawSettingsList.length;
    }
    rawSettingsList[convertedRawSettings.id] = convertedRawSettings;

    const file = path.join(__dirname, `./settings.json`);
    fs.writeFile(file, JSON.stringify(rawSettingsList), err => {
        if (err) console.log(err);
        if (startSDM) {
            writeApplicationProperties(convertedRawSettings);
        }
    });
}

// Delete a UI settings based on the id.
function deleteUISettings(id) {
    const rawSettingsList = readRawSettingsJson();
    let newIndex = 0;
    let result = [];
    for (let index in rawSettingsList) {
        if (rawSettingsList[index].id !== id) {
            rawSettingsList[index].id = newIndex;
            result[newIndex] = rawSettingsList[index];
            newIndex++;
        }
    }

    const file = path.join(__dirname, `./settings.json`);
    fs.writeFile(file, JSON.stringify(result), err => {
        if (err) console.log(err);
    });
}

// Allowed Java proxy system property keys.
const ALLOWED_PROXY_KEYS = [
    'http.proxyHost',
    'http.proxyPort',
    'http.nonProxyHosts',
    'https.proxyHost',
    'https.proxyPort',
    'https.nonProxyHosts',
    'socksProxyHost',
    'socksProxyPort',
    'socksProxyVersion',
    'java.net.useSystemProxies',
];

// Only safe characters: alphanumeric, dots, hyphens, colons, underscores, brackets, pipes, asterisks.
const SAFE_VALUE_PATTERN = /^[a-zA-Z0-9.\-:_*|\[\]]+$/;

// Validate proxy configuration. Returns true if valid, false otherwise.
function validateProxyConfig(proxyConfig) {
    if (!proxyConfig || proxyConfig.trim() === '') {
        return true;
    }

    const lines = proxyConfig.split('\n').filter(line => line.trim() !== '');
    for (const line of lines) {
        const trimmed = line.trim();
        const eqIdx = trimmed.indexOf('=');
        if (eqIdx === -1) return false;

        const key = trimmed.substring(0, eqIdx);
        const value = trimmed.substring(eqIdx + 1);

        if (!ALLOWED_PROXY_KEYS.includes(key)) return false;
        if (value === '' || !SAFE_VALUE_PATTERN.test(value)) return false;

        if (key.endsWith('Port') || key === 'socksProxyPort') {
            const port = parseInt(value, 10);
            if (isNaN(port) || port < 1 || port > 65535) return false;
        }
        if (key === 'socksProxyVersion' && value !== '4' && value !== '5') return false;
        if (key === 'java.net.useSystemProxies' && value !== 'true' && value !== 'false')
            return false;
    }
    return true;
}

// Write validated proxy config to a JVM argfile. Returns the filename.
function writeProxyJvmArgsFile(proxyConfig, profileId) {
    let content = '';

    if (proxyConfig && proxyConfig.trim() !== '') {
        if (!validateProxyConfig(proxyConfig)) {
            throw new Error('Invalid proxy configuration rejected by validation.');
        }

        const lines = proxyConfig.split('\n').filter(line => line.trim() !== '');
        for (const line of lines) {
            const trimmed = line.trim();
            content += '-D' + trimmed + '\n';
        }
    }

    const filename = `proxy-jvm-args-profile_${profileId}.txt`;
    const file = join(__dirname, '..', '..', `./${filename}`);
    fs.writeFileSync(file, content);
    return filename;
}

// Write application properties to file.
function writeApplicationProperties(rawSettings) {
    let applicationProperties = '';
    let proxyConfig = '';
    const debugConfig = readDebugConfig();

    // Override raw settings properties with debug properties.
    rawSettings.properties.forEach(rawProperty => {
        const debugProperty = debugConfig.properties.find(
            debugProperty => debugProperty.key === rawProperty.key,
        );

        // Extract proxy config separately; all other properties go to the properties string.
        if (rawProperty.key === 'proxy.config') {
            proxyConfig = debugProperty ? debugProperty.value : rawProperty.value;
        } else {
            applicationProperties += preparePropertyLine(
                rawProperty.key,
                debugProperty ? debugProperty.value : rawProperty.value,
            );
        }
    });

    // Add debug properties that are not in the raw settings.
    debugConfig.properties.forEach(debugProperty => {
        const debugPropertyFound = rawSettings.properties.find(
            rawProperty => rawProperty.key === debugProperty.key,
        );

        if (!debugPropertyFound) {
            // Extract proxy config separately; all other properties go to the properties string.
            if (debugProperty.key === 'proxy.config') {
                proxyConfig = debugProperty.value;
            } else {
                applicationProperties += preparePropertyLine(
                    debugProperty.key,
                    debugProperty.value,
                );
            }
        }
    });

    // Write proxy config to a JVM argfile (never passes through the shell).
    let proxyFilename;
    try {
        proxyFilename = writeProxyJvmArgsFile(proxyConfig, rawSettings.id);
    } catch (error) {
        console.error('Failed to write proxy configuration file:', error.message);
        return;
    }

    // Write properties to file
    const file = join(__dirname, '..', '..', `./application-profile_${rawSettings.id}.properties`);
    fs.writeFile(file, applicationProperties, err => {
        if (err) console.log(err);
        startupSdmBackend(rawSettings.mode, rawSettings.id, proxyFilename);
    });
}

// Start the SDM backend.
function startupSdmBackend(mode, id, proxyFilename) {
    const debugConfig = readDebugConfig();
    const reply = ipcRenderer.sendSync('startup-sdm-backend', {
        mode: mode,
        profileId: id,
        debug: debugConfig.debug,
        useWindow: debugConfig.useWindow,
        proxyFilename: proxyFilename,
    });
    if (reply.pid !== null) {
        checkBackend(mode);
    } else {
        console.error('Backend not started.');
    }
}

// Check if the backend is ready. If not, retry after 3 seconds.
function checkBackend(mode) {
    const modeConfig = getModeConfig(mode);
    setTimeout(() => {
        fetch(`${modeConfig.backendUrl}/actuator/health`, { method: 'GET' }).then(
            response => {
                // network error in the 4xx–5xx range
                if (!response.ok) {
                    console.error('Backend server error response (4xx–5xx).', response);
                    // recursive check
                    checkBackend(mode);
                }
                response.json().then(data => {
                    if (data.status === 'UP') {
                        console.log('Backend server is ready.');
                        startupSdmFrontend(mode);
                    } else {
                        console.error('Ready but not UP.', data);
                    }
                });
            },
            error => {
                console.error('Backend server is not reachable (error on fetch).', error);
                // recursive check
                checkBackend(mode);
            },
        );
    }, 3000);
}

// Start the SDM frontend.
function startupSdmFrontend(mode) {
    const debugConfig = readDebugConfig();
    ipcRenderer.sendSync('startup-sdm-frontend', {
        mode: mode,
        useWindow: debugConfig.useWindow,
    });
}

// Read debug config.
function readDebugConfig() {
    const file = path.join(__dirname, './debug-config.json');
    const debug = fs.readFileSync(file, 'utf8');
    return JSON.parse(debug);
}

// Check if a path is valid.
function isValidPath(path) {
    return fs.existsSync(path);
}

// Exposed API
contextBridge.exposeInMainWorld('SettingsApi', {
    deleteSettings: deleteUISettings,
    getSettingsList: getUISettingsList,
    isValidPath: isValidPath,
    saveSettings: saveUISettings,
});
