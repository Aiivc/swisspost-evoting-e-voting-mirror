/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($resource, i18nService) {
	'use strict';
	return $resource(
		'/ov-configuration/api/election_events/:electionEventId/voting_card_sets/:key/:value',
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
					'/ov-configuration/api/election_events/:electionEventId/voting_card_sets/?size=999999999',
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
			remove: {
				method: 'DELETE',
				headers: {
					'Content-Type': 'application/json; charset=utf-8',
				},
			},
			getBallotBoxes: {
				method: 'POST',
				url:
					'/ov-configuration/api/ballots/:votingCardSetId/unbound_ballot_boxes',
				updateCounters: true,
				params: {
					votingCardSetId: '@votingCardSetId',
				},
			},
			deleteAll: {
				method: 'DELETE',
				url:
					'/ov-configuration/api/election_events/:electionEventId/voting_card_sets/delete_all',
				params: {
					electionEventId: '@electionEventId',
				},
			},
		},
	);
};
