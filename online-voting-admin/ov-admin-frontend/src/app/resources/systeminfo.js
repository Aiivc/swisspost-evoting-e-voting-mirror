/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($resource) {
	'use strict';
	return $resource('/ov-configuration/system_info');
};
