/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (gettext) {
	'use strict';

	return function (input) {
		var importStatus = {
			IMPORTED: gettext('Imported'),
			FAILED: gettext('Failed'),
		};

		return importStatus[input];
	};
};
