/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($resource, i18nService) {
	'use strict';

	return $resource(
		'/ov-configuration/api/administration_authorities/:key/:value',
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
				url:
					'/ov-configuration/api/administration_authorities/has_bindings/:all',
				params: {
					all: '@all',
				},
			},
			getElectionEvents: {
				method: 'POST',
				url:
					'/ov-configuration/api/administration_authorities/:adminAuthorityId/unbound_election_events',
				updateCounters: true,
				params: {
					adminAuthorityId: '@adminAuthorityId',
				},
			},
		},
	);
};
