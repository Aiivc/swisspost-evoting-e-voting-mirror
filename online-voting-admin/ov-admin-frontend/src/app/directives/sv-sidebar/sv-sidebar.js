/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$rootScope,
	$state,
	$window,
	authenticationService,
	session,
	electionEventService,
	toast,
	gettext,
	i18nService,
) {
	'use strict';

	return {
		restrict: 'E',
		transclude: true,
		templateUrl: 'app/directives/sv-sidebar/sv-sidebar.html',
		scope: {
			titleLong: '=',
			titleShort: '=',
		},
		link: function (scope) {
			scope.isAuthorized = $rootScope.isAuthorized;
			scope.lang = i18nService.getCurrentLanguage();
			scope.languages = i18nService.availableLanguages;
			scope.defaultLanguage = i18nService.defaultLanguage;
			scope.switchLanguage = i18nService.switchLanguage;
			scope.errors = {};
			scope.user = session.user;
			scope.electionEvent = electionEventService.electionEvent;
			scope.logout = function () {
				$rootScope.$emit('logout');
			};
			scope.$on('unauthorized', function () {
				session.invalidate();
				scope.logout();
			});
		},
	};
};
