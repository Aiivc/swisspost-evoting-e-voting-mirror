/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (gettext) {
	'use strict';

	return function (input) {
		var balloBoxTest = {
			true: gettext('Test'),
			false: gettext('Regular'),
		};

		return balloBoxTest[input];
	};
};
