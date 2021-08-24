/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	Ballot,
	BallotBox,
	ElectionEvent,
	ElectoralAuthority,
	Contest,
	VotingCardSet,
	User,
) {
	'use strict';

	return {
		Ballot: Ballot,
		BallotBox: BallotBox,
		ElectionEvent: ElectionEvent,
		ElectoralAuthority: ElectoralAuthority,
		Contest: Contest,
		VotingCardSet: VotingCardSet,
		User: User,
	};
};
