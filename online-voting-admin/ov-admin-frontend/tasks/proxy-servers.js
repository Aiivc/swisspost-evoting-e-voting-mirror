/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
/**
 * Proxy Servers Tasks
 * @module tasks/proxy-servers
 */

const gulp = require('gulp');
const browserSync = require('browser-sync');
const nodemon = require('gulp-nodemon');
const proxy = require('http-proxy-middleware');

const servers = require('./proxy-servers.config');
const paths = require('../paths.json');

const {
	gulpNotify,
} = require('./helpers');

gulp.task('browser-sync', () => {

	Object.keys(servers).forEach((serverName) => {

		browserSync.create(serverName);

		const proxies = servers[serverName].proxies.map((p) => {

			return proxy(
				p.api,
				Object.assign(
					{},
					{
						changeOrigin: true, // for vhosted sites, changes host header to match to target's host
						logLevel: 'debug',
						secure: false,
					},
					p
				)
			);

		});

		const serverConfig = Object.assign(
			{},
			{
				ui: {
					port: servers[serverName].port + 1,
				},
				logLevel: 'info',
				notify: true,
				logConnections: true,
				ghostMode: false,
				logFileChanges: true,
				logPrefix: serverName,
				server: {
					baseDir: servers[serverName].baseDir,
					middleware: proxies,
				},
			},
			servers[serverName]
		);

		browserSync.get(serverName).init(serverConfig);

	});

});

/**
 * Reloads the app in browser to display the last changes
 */
const reloadBrowsers = () => {

	Object.keys(servers).forEach((serverName) => {

		browserSync.get(serverName).reload();

	});

};

/**
 * Task that will reload all the browser instances opened with browser-sync
 *
 * @task browser-sync:reload
 */
gulp.task('browser-sync:reload', (done) => {

	reloadBrowsers();

	done();

});

/**
 * Express server used as a mock api
 *
 * @task mock-api
 */
gulp.task('mock-api', (cb) => {

	let callbackCalled = false;
	let mockApiPort = '';

	if (servers.mock && servers.mock.apiPort) {

		mockApiPort += servers.mock.apiPort;

	} else {

		throw new Error(
			`Mock api configuration is wrong or missing from proxy-servers.config.js.
			Refer to tasks/README.md - "Proxy Servers Tasks" section, for details on how to fix it.`
		);

	}

	return nodemon({
		script: `${paths.mockApi.baseDir}/${paths.mockApi.entryFile}`,
		watch: [paths.mockApi.baseDir],
		ext: 'js,json',
		args: [mockApiPort, servers.mock.responsesFolder],
	})
		.on('start', () => {

			if (!callbackCalled) {

				callbackCalled = true;
				cb();

			}

		})
		.on('restart', () => {

			reloadBrowsers();

			gulpNotify('\uD83C\uDF89 Mock api reloaded!', 'Changes have been successfully applied to the mock api.');

		});

});
