/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = /*@ngInject*/ function (
	$http,
	BallotBox,
	Ballot,
	ElectoralAuthority,
) {
	'use strict';

	var remove = function (electionEventId, idsToRemove, ignoreLocked) {
		return $http({
			url:
				'/ov-configuration/api/election_events/' +
				electionEventId +
				'/ballot_boxes',
			method: 'DELETE',
			data: {
				idsToRemove: idsToRemove,
				ignoreLocked: ignoreLocked,
			},
		});
	};

	return {
		remove: remove,
		BallotBox: BallotBox,
		ballot: Ballot,
		electoralAuthority: ElectoralAuthority,
	};
};
