/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($resource, i18nService) {
	'use strict';
	return $resource(
		'/ov-configuration/api/election_events/:electionEventId/ballots/:key/:value',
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
			getContests: {
				method: 'POST',
				url:
					'/ov-configuration/api/election_events/:electionEventId/ballots/unbound_contests',
				updateCounters: true,
				params: {
					electionEventId: '@electionEventId',
				},
			},
			hasBindings: {
				method: 'POST',
				url:
					'/ov-configuration/api/election_events/:electionEventId/ballots/has_bindings/:all',
				params: {
					electionEventId: '@electionEventId',
					all: '@all',
				},
			},
			getBallotBoxes: {
				method: 'POST',
				url: '/ov-configuration/api/ballots/:ballotId/unbound_ballot_boxes',
				updateCounters: true,
				params: {
					ballotId: '@ballotId',
				},
			},
			deleteAll: {
				method: 'DELETE',
				url:
					'/ov-configuration/api/election_events/:electionEventId/ballots/delete_all',
				params: {
					electionEventId: '@electionEventId',
				},
			},
		},
	);
};
