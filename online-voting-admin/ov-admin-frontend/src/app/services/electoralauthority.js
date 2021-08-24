/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($http) {
	'use strict';

	var remove = function (electionEventId, idsToRemove, ignoreLocked) {
		return $http({
			url:
				'/ov-configuration/api/election_events/' +
				electionEventId +
				'/electoral_authorities',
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
