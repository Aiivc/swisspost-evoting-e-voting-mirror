/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($http, $q) {
	'use strict';

	function getInactiveVCs(electionEventId) {
		var deferredAbort = $q.defer();

		var request = $http({
			method: 'get',
			url:
				'/ov-configuration/api/election_events/' +
				electionEventId +
				'/voting_cards/download_inactive',
			timeout: deferredAbort.promise,
		});

		var promise = request.then(
			function (response) {
				return response;
			},
			function (response) {
				return $q.reject(response);
			},
		);

		promise.abort = function () {
			deferredAbort.resolve();
		};

		promise.finally(function () {
			promise.abort = angular.noop;
			deferredAbort = request = promise = null;
		});
		return promise;
	}

	return {
		getInactiveVCs: getInactiveVCs,
	};
};
