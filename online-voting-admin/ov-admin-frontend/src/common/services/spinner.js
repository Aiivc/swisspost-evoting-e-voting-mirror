/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
angular.module('app.service.ajaxspinner', []).run([
	'$http',
	'$rootScope',
	'$timeout',
	function ($http, $rootScope, $timeout) {
		'use strict';

		var promise = null;

		$rootScope.$watch(
			function () {
				return $http.pendingRequests;
			},
			function () {
				var reqLength = $http.pendingRequests.length;
				if (reqLength > 0 && !promise) {
					// add spinner
					promise = $timeout(function () {
						$rootScope.enableSpinner = true;
						promise = null;
					}, 1000);
				} else if (reqLength === 0) {
					// disable spinner
					$rootScope.enableSpinner = false;
					$timeout.cancel(promise);
					promise = null;
				}
			},
			true,
		);
	},
]);
