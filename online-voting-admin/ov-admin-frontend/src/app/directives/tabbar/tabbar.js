/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	return {
		restrict: 'E',
		transclude: true,
		templateUrl: 'app/directives/tabbar/tabbar.html',
		scope: {
			filterTabs: '=',
			filterActive: '=',
			onTabSelected: '=',
		},
		link: function (scope) {
			// Init
			scope.selectedTab = scope.filterActive;

			scope.filterBy = function (filter) {
				scope.onTabSelected(filter);
			};
		},
	};
};
