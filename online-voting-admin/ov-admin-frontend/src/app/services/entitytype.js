/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (gettext) {
	'use strict';

	var entityTypes = {
		AdminAuthority: {
			single: gettext('administration authority'),
			plural: gettext('administration authorities'),
			unknown: gettext('administration authority(ies)'),
		},
		Ballot: {
			single: gettext('ballot'),
			plural: gettext('ballots'),
			unknown: gettext('ballot(s)'),
		},
		BallotBox: {
			single: gettext('ballot box'),
			plural: gettext('ballot boxes'),
			unknown: gettext('ballot box(es)'),
		},
		Contest: {
			single: gettext('contest'),
			plural: gettext('contests'),
			unknown: gettext('contest(s)'),
		},
		ElectionEvent: {
			single: gettext('election event'),
			plural: gettext('election events'),
			unknown: gettext('election event(s)'),
		},
		ElectoralAuthority: {
			single: gettext('electoral authority'),
			plural: gettext('electoral authorities'),
			unknown: gettext('electoral authority(ies)'),
		},
		VotingCard: {
			single: gettext('voting card'),
			plural: gettext('voting cards'),
			unknown: gettext('voting card(s)'),
		},
		VotingCardSet: {
			single: gettext('voting card set'),
			plural: gettext('voting card sets'),
			unknown: gettext('voting card set(s)'),
		},
	};

	var getEntityType = function (entity) {
		return entityTypes[entity];
	};

	return {
		getEntityType: getEntityType,
	};
};
