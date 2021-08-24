/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (gettext) {
	'use strict';

	return {
		STATUS_NEW: gettext('New'),
		STATUS_LOCKED: gettext('Locked'),
		STATUS_SIGNED: gettext('Signed'),
		STATUS_CLOSED: gettext('Closed'),
		STATUS_MIXED: gettext('Mixed'),
		TYPE_REGULAR: gettext('Regular'),
		TYPE_TEST: gettext('Test'),
		NEXTSTEP_NEW: gettext('To lock'),
		NEXTSTEP_LOCKED: gettext('To sync'),
		NEXTSTEP_SIGNED: gettext('Done'),
		NEXTSTEP_CLOSED: gettext('To mix'),
		NEXTSTEP_MIXED: gettext('To sync'),
	};
};
