/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($resource, i18nService) {
	'use strict';
	return $resource(
		'/ov-configuration/api/election_events/:electionEventId/electoral_authorities/:key/:value',
		null,
		{
			get: {
				method: 'GET',
				transformResponse: function (data) {
					return i18nService.convertModificationDateInEntitiesFromData(data);
				},
			},
			getAll: {
				// Get all entities, no pagination
				method: 'GET',
				url:
					'/ov-configuration/api/election_events/:electionEventId/electoral_authorities/?size=999999999',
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
					'/ov-configuration/api/election_events/:electionEventId/electoral_authorities/has_bindings/:all',
				params: {
					electionEventId: '@electionEventId',
					all: '@all',
				},
			},
			getBallotBoxes: {
				method: 'POST',
				url:
					'/ov-configuration/api/electoral_authorities/:electoralAuthorityId/unbound_ballot_boxes',
				updateCounters: true,
				params: {
					electoralAuthorityId: '@electoralAuthorityId',
				},
			},
			deleteAll: {
				method: 'DELETE',
				url:
					'/ov-configuration/api/election_events/:electionEventId/electoral_authorities/delete_all',
				params: {
					electionEventId: '@electionEventId',
				},
			},
		},
	);
};
