/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (i18nService) {
	'use strict';

	return function (item) {
		return i18nService.contestLanguagesMap[item];
	};
};
