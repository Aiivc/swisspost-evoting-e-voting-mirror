/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
/**
 * Proxy Server Config file
 * -------------------------------------------------------------------------------------
 * Refer to README.md - "Proxy Servers" if the comments are not answering your questions
 */

const paths = require('../paths.json');

module.exports = {
	mock: {
		// Port to be used by mock-api server
		apiPort: 8080,
		// Specifies the sub-folder from where the responses should be served. Relative to the server script
		responsesFolder: 'responses', // No trailing slash
		// If true, the mock server will be opened in a browser window when *dev * task finished running
		open: true,
		// Port used to access the FE app. Full access url http://localhost:3010
		port: 3010,
		// If open is true, the first browser window will be opened at URL + startPath
		startPath: '/',
		// Path to the FE app files
		baseDir: paths.global.build,
		// enable https whenever the API runs also under https
		https: true,
		// The ajax requests, the FE app will make to an API,
		// can be proxied to a local or external server
		proxies: [
			{
				// Requests coming to this path will be proxied to the target host
				api: '/ov-configuration',
				// Where the real API really is
				target: 'http://localhost:8000/ov-configuration', // No trailing slash
				pathRewrite: {
					// rewrite path so requests like /api1/something will be proxied to http://localhost:8095/something
					'^/ov-configuration': '/ov-configuration',
				},
			},
		],
	},
	dev: {
		open: false,
		port: 3020,
		startPath: '/',
		baseDir: paths.global.build,
		// enable https whenever the API runs also under https
		https: true,
		proxies: [
			{
				api: '/ov-configuration',
				target: 'https://admin-'.concat(process.env.USERNAME, '-svote-dev.iaas.scytlprojects.net'),
				pathRewrite: {
					'^/ov-configuration': '/ov-configuration',
				},
			},
		],
	},
	qa: {
		open: false,
		port: 3030,
		baseDir: paths.global.build,
		proxies: [
			{
				api: '/api1',
				target: 'http://someurl.tld:8080/api1',
			},
			{
				api: '/api2',
				target: 'http://someurl.tld:8080/api2',
			},
		],
	},
};
