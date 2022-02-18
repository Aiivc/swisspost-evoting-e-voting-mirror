/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($resource) {
	'use strict';
	return $resource('/ov-configuration/api/profile', null, {
		update: {
			method: 'PUT',
		},
	});
};
