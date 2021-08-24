/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($http) {
	'use strict';

	var remove = function (idsToRemove) {
		return $http({
			url: '/ov-configuration/api/data/imports',
			method: 'DELETE',
			data: {
				idsToRemove: idsToRemove,
			},
		});
	};

	return {
		remove: remove,
	};
};
