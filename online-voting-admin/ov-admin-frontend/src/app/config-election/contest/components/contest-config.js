/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($stateParams, contestConstants) {
	'use strict';

	'ngInject';

	var _ = require('lodash');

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
			'app/config-election/contest/components/contest-config.tpl.html',
		link: function ($scope) {
			$scope.contestConstants = contestConstants;
			$scope.creating = !$stateParams.contest || $stateParams.contest === 'new';

			var question, emptyQuestion;
			$scope.$watch('localData.selectedMode', function (selection) {
				if (
					$scope.data &&
					(selection === contestConstants.MODE_LIST_ONLY ||
						selection === contestConstants.MODE_LC)
				) {
					_.each($scope.data, function (entity) {
						question = _.find(entity.questions, {
							alias: contestConstants.TEXT_LIST_ONLY,
						});

						if (!question) {
							emptyQuestion = {
								accumulation: 1,
								writeIn: false,
								blankText: '',
								fusions: [],
							};
							emptyQuestion.alias = contestConstants.TEXT_LIST_ONLY;
							entity.questions.push(emptyQuestion);
						}
					});
				}

				if (
					$scope.data &&
					(selection === contestConstants.MODE_CANDIDATE_ONLY ||
						selection === contestConstants.MODE_LC)
				) {
					_.each($scope.data, function (entity) {
						question = _.find(entity.questions, {
							alias: contestConstants.TEXT_CANDIDATE_ONLY,
						});

						if (!question) {
							emptyQuestion = {
								accumulation: 1,
								writeIn: false,
							};
							emptyQuestion.alias = contestConstants.TEXT_CANDIDATE_ONLY;
							entity.questions.push(emptyQuestion);
						}
					});
				}

				if ($scope.data && $scope.localData) {
					$scope.updateQuestionsRefs($scope.data, $scope.localData);
				}
			});
		},
	};
};
