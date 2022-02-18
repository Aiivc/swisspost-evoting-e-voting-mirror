/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
var _ = require('lodash');

module.exports = /*@ngInject*/ function ($q, $injector, $rootScope, session) {
	'use strict';

	return {
		response: function (response) {
			if (
				(response.config.method === 'DELETE' ||
					response.config.updateCounters) &&
				!response.config.ignoreCounters
			) {
				var electionEventService = $injector.get('electionEventService');
				if (electionEventService.electionEvent.id) {
					electionEventService.updateCounters();
				}
			}

			return response;
		},
		responseError: function (rejection) {
			var hideUrl = '/ov-configuration/profile';
			var session = $injector.get('session');
			var hide =
				rejection.config.url.indexOf(hideUrl) === -1 ||
				(rejection.config.url.indexOf(hideUrl) >= 0 && session.authenticated);
			var $state = $injector.get('$state');
			var $mdDialog = $injector.get('$mdDialog');

			if (hide) {
				if (rejection.status === 401) {
					$mdDialog.cancel();

					if (session.authenticated) {
						$rootScope.$broadcast('unauthorized');
					} else {
						$rootScope.$emit('logout');
					}
				} else if (rejection.status === 404) {
					$state.go('error-404', {}, {location: 'replace'});
				} else if (rejection.status === 403) {
					$state.go('error-403', {}, {location: 'replace'});
				}
			}

			return $q.reject(rejection);
		},
	};
};
