/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { FormControl } from '@angular/forms';
import { ProxyConfigValidator } from './proxy-config.validator';

describe('ProxyConfigValidator', () => {
    const validator = ProxyConfigValidator.validate();
    const validate = (value: string) => validator(new FormControl(value));

    describe('should accept valid proxy configurations', () => {
        it('should accept empty value', () => {
            expect(validate('')).toBeNull();
        });

        it('should accept null value', () => {
            expect(validator(new FormControl(null))).toBeNull();
        });

        it('should accept whitespace-only value', () => {
            expect(validate('   ')).toBeNull();
        });

        it('should accept a single valid proxy host', () => {
            expect(validate('http.proxyHost=proxy.example.com')).toBeNull();
        });

        it('should accept a single valid proxy port', () => {
            expect(validate('http.proxyPort=8080')).toBeNull();
        });

        it('should accept multiple valid lines', () => {
            const config = [
                'http.proxyHost=proxy.example.com',
                'http.proxyPort=8080',
                'https.proxyHost=proxy.example.com',
                'https.proxyPort=443',
            ].join('\n');
            expect(validate(config)).toBeNull();
        });

        it('should accept lines with empty lines between them', () => {
            const config = 'http.proxyHost=proxy.example.com\n\nhttps.proxyPort=443';
            expect(validate(config)).toBeNull();
        });

        it('should accept IPv4 addresses as host values', () => {
            expect(validate('http.proxyHost=192.168.1.1')).toBeNull();
        });

        it('should accept bracketed IPv6 addresses as host values', () => {
            expect(validate('http.proxyHost=[::1]')).toBeNull();
        });

        it('should accept hostnames with hyphens', () => {
            expect(validate('http.proxyHost=my-proxy-server.corp.example.com')).toBeNull();
        });

        it('should accept nonProxyHosts with pipe-separated entries', () => {
            expect(validate('http.nonProxyHosts=localhost|*.example.com|10.0.0.1')).toBeNull();
        });

        it('should accept nonProxyHosts with wildcard only', () => {
            expect(validate('http.nonProxyHosts=*')).toBeNull();
        });

        it('should accept java.net.useSystemProxies=true', () => {
            expect(validate('java.net.useSystemProxies=true')).toBeNull();
        });

        it('should accept java.net.useSystemProxies=false', () => {
            expect(validate('java.net.useSystemProxies=false')).toBeNull();
        });

        it('should accept socksProxyHost', () => {
            expect(validate('socksProxyHost=socks.example.com')).toBeNull();
        });

        it('should accept socksProxyPort', () => {
            expect(validate('socksProxyPort=1080')).toBeNull();
        });

        it('should accept socksProxyVersion=4', () => {
            expect(validate('socksProxyVersion=4')).toBeNull();
        });

        it('should accept socksProxyVersion=5', () => {
            expect(validate('socksProxyVersion=5')).toBeNull();
        });

        it('should accept port 1 (minimum)', () => {
            expect(validate('http.proxyPort=1')).toBeNull();
        });

        it('should accept port 65535 (maximum)', () => {
            expect(validate('http.proxyPort=65535')).toBeNull();
        });

        it('should accept https.nonProxyHosts', () => {
            expect(validate('https.nonProxyHosts=localhost|127.0.0.1')).toBeNull();
        });
    });

    describe('should reject unknown property keys', () => {
        it('should reject arbitrary keys', () => {
            expect(validate('arbitrary.key=value')).not.toBeNull();
        });

        it('should reject ftp proxy keys', () => {
            expect(validate('ftp.proxyHost=proxy.example.com')).not.toBeNull();
        });

        it('should reject keys that are prefixes of valid keys', () => {
            expect(validate('http.proxy=value')).not.toBeNull();
        });

        it('should reject keys that are suffixes of valid keys', () => {
            expect(validate('proxyHost=value')).not.toBeNull();
        });
    });

    describe('should reject invalid values', () => {
        it('should reject empty values', () => {
            expect(validate('http.proxyHost=')).not.toBeNull();
        });

        it('should reject port 0', () => {
            expect(validate('http.proxyPort=0')).not.toBeNull();
        });

        it('should reject port 65536', () => {
            expect(validate('http.proxyPort=65536')).not.toBeNull();
        });

        it('should reject non-numeric port', () => {
            expect(validate('http.proxyPort=abc')).not.toBeNull();
        });

        it('should reject invalid boolean for useSystemProxies', () => {
            expect(validate('java.net.useSystemProxies=yes')).not.toBeNull();
        });

        it('should reject invalid socksProxyVersion', () => {
            expect(validate('socksProxyVersion=3')).not.toBeNull();
        });
    });

    describe('should reject lines with missing equals sign', () => {
        it('should reject a line without equals sign', () => {
            expect(validate('http.proxyHost')).not.toBeNull();
        });

        it('should reject plain text', () => {
            expect(validate('this is not a proxy config')).not.toBeNull();
        });
    });

    describe('should reject OS command injection payloads', () => {
        it('should reject semicolon injection', () => {
            expect(validate('http.proxyHost=proxy.example.com; rm -rf /')).not.toBeNull();
        });

        it('should reject ampersand injection', () => {
            expect(validate('http.proxyHost=proxy.example.com & calc.exe')).not.toBeNull();
        });

        it('should reject pipe injection', () => {
            expect(validate('http.proxyHost=proxy.example.com | cat /etc/passwd')).not.toBeNull();
        });

        it('should reject backtick injection', () => {
            expect(validate('http.proxyHost=`whoami`')).not.toBeNull();
        });

        it('should reject dollar sign injection', () => {
            expect(validate('http.proxyHost=$(whoami)')).not.toBeNull();
        });

        it('should reject double quote injection', () => {
            expect(validate('http.proxyHost="proxy" && calc')).not.toBeNull();
        });

        it('should reject single quote injection', () => {
            expect(validate("http.proxyHost='proxy'")).not.toBeNull();
        });

        it('should reject newline in value injection', () => {
            expect(validate('http.proxyHost=proxy\n-Dmalicious=true')).not.toBeNull();
        });

        it('should reject angle bracket injection', () => {
            expect(validate('http.proxyHost=proxy>output.txt')).not.toBeNull();
        });

        it('should reject backslash injection', () => {
            expect(validate('http.proxyHost=proxy\\..\\..\\windows\\system32')).not.toBeNull();
        });

        it('should reject curly brace injection', () => {
            expect(validate('http.proxyHost=${IFS}')).not.toBeNull();
        });

        it('should reject percent injection (Windows)', () => {
            expect(validate('http.proxyHost=%COMSPEC%')).not.toBeNull();
        });

        it('should reject caret injection (Windows cmd escape)', () => {
            expect(validate('http.proxyHost=proxy^&calc')).not.toBeNull();
        });

        it('should reject exclamation mark injection (Windows delayed expansion)', () => {
            expect(validate('http.proxyHost=!COMSPEC!')).not.toBeNull();
        });

        it('should reject tilde injection', () => {
            expect(validate('http.proxyHost=~root')).not.toBeNull();
        });

        it('should reject hash injection', () => {
            expect(validate('http.proxyHost=#comment')).not.toBeNull();
        });

        it('should reject space in host value', () => {
            expect(validate('http.proxyHost=proxy host')).not.toBeNull();
        });

        it('should reject complete injection payload through quote escaping', () => {
            expect(validate('http.proxyHost=foo" & calc.exe & echo "')).not.toBeNull();
        });
    });
});
