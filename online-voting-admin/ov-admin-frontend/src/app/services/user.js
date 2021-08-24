/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = /*@ngInject*/ function ($http) {
	'use strict';

	var remove = function (idsToRemove) {
		return $http({
			url: '/ov-configuration/api/user_management',
			method: 'DELETE',
			data: {
				idsToRemove: idsToRemove,
				ignoreLocked: true,
			},
		});
	};

	var changePassword = function (newPassword, confirmPassword) {
		return $http({
			url: '/ov-configuration/api/profile',
			method: 'PUT',
			data: {
				idsToRemove: idsToRemove,
				ignoreLocked: true,
			},
		});
	};

	return {
		remove: remove,
	};
};
