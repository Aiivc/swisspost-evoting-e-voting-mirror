/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

module.exports = angular
	.module('app.legal', ['ui.router'])

	.controller('legal', function (
		$scope,
		$rootScope,
		$stateParams,
		sessionService,
	) {
		'ngInject';

		sessionService.setState('');
		sessionService.setElectionEventId($stateParams.eeid);

		$rootScope.requestedLang = $stateParams.lang ? $stateParams.lang : null;

		$scope.INVALID_EEID = !new RegExp('^[0-9a-fA-F]{32}$').test(sessionService.getElectionEventId());

		$scope.errors = {};
		$scope.data = {};
	}).name;
