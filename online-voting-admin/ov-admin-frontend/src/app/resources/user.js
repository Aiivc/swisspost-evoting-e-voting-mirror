/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($resource, i18nService) {
	'use strict';
	return $resource('/ov-configuration/api/user_management/:key/:value', null, {
		get: {
			method: 'GET',
			transformResponse: function (data) {
				return i18nService.convertModificationDateInEntitiesFromData(data);
			},
		},
		update: {
			method: 'PUT',
			transformResponse: function (data) {
				return i18nService.convertModificationDateInEntitiesFromData(data);
			},
		},
	});
};
