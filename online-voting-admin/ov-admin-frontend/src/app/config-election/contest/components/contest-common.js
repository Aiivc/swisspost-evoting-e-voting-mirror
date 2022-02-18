/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($stateParams, contestService) {
	'use strict';

	'ngInject';

	return {
		restrict: 'EA',
		scope: {
			data: '=ngModel',
			aform: '=',
			idiom: '=',
		},
		templateUrl:
			'app/config-election/contest/components/contest-common.tpl.html',
		//controller: 'ContestBaseController',
		link: function ($scope) {
			$scope.creating = !$stateParams.contest || $stateParams.contest === 'new';
			$scope.contestTypes = contestService.getContestTypes();
			$scope.contestType = $stateParams.contestType;
			$scope.contestStrings =
				$scope.contestTypes[$stateParams.contestType].strings;
		},
	};
};
