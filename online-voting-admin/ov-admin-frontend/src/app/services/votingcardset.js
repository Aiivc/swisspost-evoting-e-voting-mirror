/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($http) {
	'use strict';

	var remove = function (electionEventId, idsToRemove, ignoreLocked) {
		return $http({
			url:
				'/ov-configuration/api/election_events/' +
				electionEventId +
				'/voting_card_sets',
			method: 'DELETE',
			data: {
				idsToRemove: idsToRemove,
				ignoreLocked: ignoreLocked,
			},
		});
	};

	return {
		remove: remove,
	};
};
