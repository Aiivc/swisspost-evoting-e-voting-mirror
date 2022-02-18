/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
angular.module('lodash', []).factory('_', function ($window) {
	'use strict';

	return $window._;
});
