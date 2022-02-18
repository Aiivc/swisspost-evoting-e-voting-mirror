/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$state,
	$rootScope,
	$mdSidenav,
	navigation,
	i18nService,
) {
	'use strict';

	return {
		restrict: 'E',
		transclude: true,
		templateUrl: 'app/directives/toolbar/toolbar.html',
		scope: {
			title: '@',
			back: '&',
			list: '=',
		},
		link: function (scope) {
			scope.lang = i18nService.getCurrentLanguage();
			scope.languages = i18nService.availableLanguages;
			scope.defaultLanguage = i18nService.defaultLanguage;
			scope.switchLanguage = i18nService.switchLanguage;

			scope.switchLanguage(scope.lang);

			// call back() function in enclosing scope
			scope.goBack = function () {
				if (scope.back()) {
					// use back function if specified
					scope.back()();
				} else {
					// else let navigation service handle it
					navigation.goBack();
				}
			};

			scope.toggleLeftMenu = function () {
				var target = angular.element(document.getElementById('side-menu'));
				target.toggleClass('is-closed');
			};
		},
	};
};
