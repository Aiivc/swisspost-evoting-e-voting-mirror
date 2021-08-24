/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (gettext) {
	'use strict';

	return function (input) {
		var vcStatus = {
			EMPTY: gettext('Empty'),
			NOT_SENT: gettext('Not sent'),
			SENT_BUT_NOT_CAST: gettext('Sent but not cast'),
			CHOICE_CODES_FAILED: gettext('Choice codes failed'),
			WRONG_BALLOT_CASTING_KEY: gettext('Wrong ballot casting key'),
			CAST: gettext('Cast'),
			BLOCKED: gettext('Blocked'),
			NONE: gettext('None'),
		};
		return vcStatus[input];
	};
};
