/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = /*@ngInject*/ function ($http, AdminAuthority) {
	'use strict';

	var remove = function (idsToRemove, ignoreLocked) {
		return $http({
			url: '/ov-configuration/api/administration_authorities',
			method: 'DELETE',
			data: {
				idsToRemove: idsToRemove,
				ignoreLocked: ignoreLocked,
			},
		});
	};

	return {
		remove: remove,
		AdminAuthorityResource: AdminAuthority,
	};
};
