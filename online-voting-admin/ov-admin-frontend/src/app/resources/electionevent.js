/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($resource, i18nService) {
	'use strict';

	return $resource(
		'/ov-configuration/api/election_events/:fieldName/:id',
		null,
		{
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
			hasBindings: {
				method: 'POST',
				url: '/ov-configuration/api/election_events/has_bindings',
			},
			getCounters: {
				method: 'GET',
				url: '/ov-configuration/api/election_events/:id/counters',
			},
			getLocales: {
				method: 'GET',
				url:
					'/ov-configuration/api/election_events/:electionEventId/content/locale/settings',
			},
		},
	);
};
