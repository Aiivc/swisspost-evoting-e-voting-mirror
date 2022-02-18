/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (gettext, gettextCatalog) {
	'use strict';

	var getString = function (message, context) {
		return gettextCatalog.getString(message, context);
	};

	return {
		gettext: gettext,
		getString: getString,
	};
};
