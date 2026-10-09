/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

const ALLOWED_PROXY_KEYS = new Set([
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
]);

const HOST_PATTERN = /^[a-zA-Z0-9]([a-zA-Z0-9.:-]*[a-zA-Z0-9])?$|^\[[a-fA-F0-9:]+\]$/;
const PORT_PATTERN = /^[0-9]{1,5}$/;
const NON_PROXY_HOSTS_ENTRY_PATTERN = /^\*?\.?[a-zA-Z0-9]([a-zA-Z0-9.-]*[a-zA-Z0-9])?$|^\*$/;

type ValueValidator = (value: string) => string | null;

const validateHost: ValueValidator = value => (HOST_PATTERN.test(value) ? null : 'invalid_host');

const validatePort: ValueValidator = value => {
    if (!PORT_PATTERN.test(value)) {
        return 'invalid_port';
    }
    const port = Number.parseInt(value, 10);
    return port >= 1 && port <= 65535 ? null : 'invalid_port';
};

const validateNonProxyHosts: ValueValidator = value => {
    const entries = value.split('|');
    return entries.every(entry => NON_PROXY_HOSTS_ENTRY_PATTERN.test(entry))
        ? null
        : 'invalid_non_proxy_hosts';
};

const validateBoolean: ValueValidator = value =>
    value === 'true' || value === 'false' ? null : 'invalid_boolean';

const validateSocksVersion: ValueValidator = value =>
    value === '4' || value === '5' ? null : 'invalid_socks_version';

const VALUE_VALIDATORS: ReadonlyMap<string, ValueValidator> = new Map([
    ['http.proxyHost', validateHost],
    ['http.proxyPort', validatePort],
    ['http.nonProxyHosts', validateNonProxyHosts],
    ['https.proxyHost', validateHost],
    ['https.proxyPort', validatePort],
    ['https.nonProxyHosts', validateNonProxyHosts],
    ['socksProxyHost', validateHost],
    ['socksProxyPort', validatePort],
    ['socksProxyVersion', validateSocksVersion],
    ['java.net.useSystemProxies', validateBoolean],
]);

export class ProxyConfigValidator {
    static validate(): ValidatorFn {
        return (control: AbstractControl): ValidationErrors | null => {
            const value = control.value;
            if (!value || value.trim() === '') {
                return null;
            }

            const lines = value.split('\n').filter((line: string) => line.trim() !== '');
            for (const line of lines) {
                const trimmed = line.trim();
                const error = ProxyConfigValidator.validateLine(trimmed);
                if (error) {
                    return { proxyConfig: { invalidLine: trimmed, reason: error } };
                }
            }

            return null;
        };
    }

    private static validateLine(line: string): string | null {
        const equalsIndex = line.indexOf('=');
        if (equalsIndex === -1) {
            return 'missing_equals';
        }

        const key = line.substring(0, equalsIndex);
        const value = line.substring(equalsIndex + 1);

        if (!ALLOWED_PROXY_KEYS.has(key)) {
            return 'unknown_key';
        }

        if (value === '') {
            return 'empty_value';
        }

        const validator = VALUE_VALIDATORS.get(key);
        return validator ? validator(value) : 'unknown_key';
    }
}
