/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	gettext,
	$stateParams,
	translationService,
	helpers,
	contestConstants,
) {
	'use strict';

	'ngInject';

	var _ = require('lodash');
	$scope.control = true;
	$scope.expanded = false;

	var getAliasOccurrences = function (element, alias) {
		var count = 0;
		if (element.alias === alias) {
			count++;
		}

		if (element.children && element.children.length > 0) {
			_.each(element.children, function (child) {
				count += getAliasOccurrences(child, alias);
			});
		}

		return count;
	};

	var updateAliasInAttributes = function (attributes, item) {
		var attributeToUpdate = _.find(attributes, {id: item.id});

		if (attributeToUpdate) {
			attributeToUpdate.alias = item.alias;
		} else {
			_.each(attributes, function (attribute) {
				if (attribute.children) {
					updateAliasInAttributes(attribute.children, item);
				}
			});
		}
	};

	var updateAliasInQuestions = function (questions, item) {
		var oldAlias = item.oldAlias ? item.oldAlias : item.id;
		var questionToUpdate = _.find(questions, {alias: oldAlias});
		if (questionToUpdate) {
			questionToUpdate.alias = item.alias;

			_.each($scope.localData.questionsRefs, function (questionRef) {
				if (questionRef[oldAlias]) {
					questionRef[item.alias] = questionRef[oldAlias];
					delete questionRef[oldAlias];
				}
			});

			$scope.updateQuestionsRefs($scope.data, $scope.localData);
		}
	};

	var updateAlias = function (item) {
		_.each($scope.data, function (entity) {
			updateAliasInQuestions(entity.questions, item);
			updateAliasInAttributes(entity.attributes, item);
		});

		item.oldAlias = item.alias;
	};

	var verifyAlias = function (field, alias) {
		var timesFound = _.reduce(
			$scope.data[0].attributes,
			function (count, attr) {
				return count + getAliasOccurrences(attr, alias);
			},
			0,
		);

		var isValidAlias = timesFound === 1;
		field.$setValidity('validationAliasError', isValidAlias);

		return isValidAlias;
	};

	var verifyAllAliases = function () {
		angular.forEach($scope.aform, function (field, key) {
			if (
				typeof field === 'object' &&
				field.hasOwnProperty('$modelValue') &&
				field.$name.indexOf('alias_check') > -1 &&
				field.$modelValue !== ''
			) {
				verifyAlias(field, field.$modelValue);
			}
		});
	};

	/**
	 * Check if all the alias are unique
	 * @action blur
	 * @param item {object}, field {aform}
	 */
	$scope.checkAlias = function (item, field) {
		if (
			item.alias &&
			item.alias.trim().length > 0 &&
			item.alias !== item.oldAlias
		) {
			var isValidAlias = verifyAlias(field, item.alias);

			if (isValidAlias) {
				updateAlias(item);
			}
		}
		verifyAllAliases();
	};

	var emptyQuestion = {
		max: 1,
		min: 1,
		accumulation: 1,
		writeIn: false,
		blankText: '',
		fusions: [],
	};

	var addQuestion = function (entity, localId) {
		emptyQuestion.alias = localId;
		entity.questions.push(angular.copy(emptyQuestion));
	};

	/**
	 * Adding a question for a contest
	 * @action
	 */
	$scope.addParent = function () {
		var extraDataValues = _.reduce(
			$scope.localData.parentColumns[0],
			function (accum, col) {
				accum.push(
					angular.copy(contestConstants.EMPTY_ATTRIBUTE_EXTRA_DATA_VALUE),
				);
				return accum;
			},
			[],
		);

		var baseParent = {
			id: $scope.getUuid(),
			alias: '',
			extraDataType: contestConstants.options.parent.TYPE,
			attributeExtraDataValues: extraDataValues,
			children: [],
		};

		_.each($scope.data, function (entity) {
			entity.attributes.push(angular.copy(baseParent));
			addQuestion(entity, baseParent.id);
		});
	};

	/**
	 * Removing a parent for a contest (warning if the parent have children inside)
	 * @action
	 */
	$scope.removeParent = function (item, collection, event, index, idiom) {
		if (item) {
			if (item.children && item.children.length > 0) {
				//Change the message for the different electoral models
				var modalText = '';
				if ($stateParams.contestType === contestConstants.OPTIONS) {
					modalText = translationService.gettext(
						'This question has {{variable}} answer(s). Are you sure you want to delete it?',
					);
				} else if ($stateParams.contestType === contestConstants.LC) {
					modalText = translationService.gettext(
						'This list has {{variable}} candidate(s). Are you sure you want to delete it?',
					);
				}

				var confirm = helpers.modal.confirm(
					translationService.gettext('Delete list?'),
					translationService.getString(modalText, {
						variable: item.children.length,
					}),
					event,
				);

				helpers.modal.show(confirm).then(
					function () {
						$scope.remove(item, collection, undefined, undefined, index);
					},
					function () {
						// do nothing
					},
				);
			} else {
				$scope.remove(item, collection, undefined, undefined, index);
			}
			$scope.updateQuestionsRefs($scope.data, $scope.localData);
			verifyAllAliases();
		}
	};

	/**
	 * Remove answer from a question of the contest
	 * @action button
	 */
	$scope.remove = function (item) {
		if (item) {
			_.each($scope.data, function (entity) {
				_.remove(entity.attributes, {id: item.id});
				_.remove(entity.questions, {alias: item.alias});
				delete $scope.localData.questionsRefs[item.alias];
			});

			if ($scope.aform.$pristine) {
				$scope.aform.$setDirty();
			}
		}
	};

	/**
	 * Adding a children in a parent for a contest
	 * @action
	 */
	$scope.addChildren = function (parent) {
		var extraDataValues = _.reduce(
			$scope.localData.childrenColumns[0],
			function (accum, col) {
				accum.push(
					angular.copy(contestConstants.EMPTY_ATTRIBUTE_EXTRA_DATA_VALUE),
				);
				return accum;
			},
			[],
		);

		var baseChild = {
			id: $scope.getUuid(),
			alias: '',
			extraDataType: contestConstants.options.children.TYPE,
			attributeExtraDataValues: extraDataValues,
		};

		_.each($scope.data, function (entity) {
			var attribute = _.find(entity.attributes, {id: parent.id});

			if (attribute) {
				if (!attribute.children) {
					attribute.children = [];
				}

				attribute.children.push(angular.copy(baseChild));
			}
		});
	};

	/**
	 * Remove children in a parent for a contest
	 * @action
	 */
	$scope.removeChildren = function (item, parent) {
		if (item) {
			if (parent.id) {
				var attribute;
				_.each($scope.data, function (contest) {
					attribute = _.find(contest.attributes, {id: parent.id});
					if (attribute) {
						_.remove(attribute.children, {id: item.id});
					}
				});
			} else {
				_.remove(parent.children, item);
			}
			verifyAllAliases();
		}
	};

	$scope.getUuid = function () {
		return 'local_' + $scope.getRandomInt(0, 1000000000000);
	};

	$scope.getRandomInt = function (min, max) {
		min = Math.ceil(min);
		max = Math.floor(max);
		return Math.floor(Math.random() * (max - min)) + min;
	};
};
