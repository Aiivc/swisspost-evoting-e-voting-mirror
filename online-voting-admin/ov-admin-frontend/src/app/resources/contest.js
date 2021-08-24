/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($resource, i18nService) {
	'use strict';
	return $resource(
		'/ov-configuration/api/election_events/:electionEventId/contests/:key/:value',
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
			save: {
				method: 'POST',
				url:
					'/ov-configuration/api/election_events/:electionEventId/contests/create',
				params: {
					electionEventId: '@electionEventId',
				},
			},
			hasBindings: {
				method: 'POST',
				url:
					'/ov-configuration/api/election_events/:electionEventId/contests/has_bindings/:all',
				params: {
					electionEventId: '@electionEventId',
					all: '@all',
				},
			},
			getBallots: {
				method: 'POST',
				url:
					'/ov-configuration/api/election_events/:electionEventId/contests/unbound_ballots',
				updateCounters: true,
				params: {
					electionEventId: '@electionEventId',
				},
			},
			deleteAll: {
				method: 'DELETE',
				url:
					'/ov-configuration/api/election_events/:electionEventId/contests/delete_all',
				params: {
					electionEventId: '@electionEventId',
				},
			},
		},
	);
};
