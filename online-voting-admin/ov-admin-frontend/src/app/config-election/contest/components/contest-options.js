/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (contestService, $stateParams, contestConstants) {
	'use strict';

	'ngInject';

	return {
		restrict: 'EA',
		scope: {
			data: '=ngModel',
			aform: '=',
			idiom: '=',
			localData: '=',
			updateQuestionsRefs: '=',
		},
		templateUrl:
			'app/config-election/contest/components/contest-options.tpl.html',
		controller: 'ContestOptionsController',
		link: function ($scope) {
			$scope.contestTypes = contestService.getContestTypes();
			$scope.contestType = $stateParams.contestType;
			$scope.contestStrings =
				$scope.contestTypes[$stateParams.contestType].strings;
			$scope.contestConstants = contestConstants;
		},
	};
};
