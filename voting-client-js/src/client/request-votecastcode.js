/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* global require */
/* global OV */

module.exports = (function () {
	'use strict';

	const Q = require('q');

	// Do nothing
	return function () {
		const deferred = Q.defer();

		return deferred.promise;
	};
})();
