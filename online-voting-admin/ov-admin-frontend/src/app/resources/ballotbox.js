/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($resource, i18nService) {
	'use strict';
	return $resource(
		'/ov-configuration/api/election_events/:electionEventId/ballot_boxes/:key/:value',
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
					'/ov-configuration/api/election_events/:electionEventId/ballot_boxes/has_bindings/:all',
				params: {
					electionEventId: '@electionEventId',
					all: '@all',
				},
			},
			getVotingCardSets: {
				method: 'POST',
				url:
					'/ov-configuration/api/ballot_boxes/:ballotBoxId/unbound_voting_card_sets',
				updateCounters: true,
				params: {
					ballotBoxId: '@ballotBoxId',
				},
			},
			deleteAll: {
				method: 'DELETE',
				url:
					'/ov-configuration/api/election_events/:electionEventId/ballot_boxes/delete_all',
				params: {
					electionEventId: '@electionEventId',
				},
			},
		},
	);
};
