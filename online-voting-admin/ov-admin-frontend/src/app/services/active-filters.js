/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	// Init filters
	var activeFilters = {};

	var setActiveFilter = function (target, value) {
		activeFilters[target] = value;
	};

	var getActiveFilter = function (target) {
		return activeFilters[target];
	};

	return {
		getActiveFilter: getActiveFilter,
		setActiveFilter: setActiveFilter,
	};
};
