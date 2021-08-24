/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	gettext,
	$stateParams,
	translationService,
	helpers,
	contestConstants,
	modal,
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

	var updateAlias = function (item) {
		var questionToUpdate;
		_.each($scope.data, function (entity) {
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
				field.$modelValue !== '' &&
				field.$viewValue !== ''
			) {
				verifyAlias(field, field.$modelValue);
			}
		});
	};

	/**
	 * Check if all the alias are unique
	 * @action blur
	 * @param text {string}, data {object}, item {aform}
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

	/**
	 * Adding a list for a contest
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
			extraDataType: contestConstants.listsAndCandidates.parent.TYPE,
			attributeExtraDataValues: extraDataValues,
			children: [],
		};

		_.each($scope.data, function (entity) {
			entity.attributes.push(angular.copy(baseParent));
		});
	};

	/**
	 * Removing a parent for a contest (warning if the parent have children inside)
	 * @action
	 */
	$scope.removeParent = function (item) {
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
				);

				helpers.modal.show(confirm).then(
					function () {
						$scope.remove(item);
					},
					function () {
						// do nothing
					},
				);
			} else {
				$scope.remove(item);
			}
			verifyAllAliases();
		}
	};

	/**
	 * Remove list from a contest
	 * @action button
	 */
	$scope.remove = function (item) {
		if (item) {
			var itemToRemove;
			_.each($scope.data, function (entity) {
				_.remove(entity.attributes, {id: item.id});
			});

			if ($scope.aform.$pristine) {
				$scope.aform.$setDirty();
			}

			_.each(item.children, function (candidate) {
				removeAlliance(candidate.id);
			});
		}
	};

	function createNewAlliance(existingCandId, newCandId) {
		var added = _.reduce(
			$scope.localData.alliances,
			function (added, group) {
				if (_.includes(group, existingCandId)) {
					group.push(newCandId);
					return true;
				}
				return added;
			},
			false,
		);

		if (!added) {
			$scope.localData.alliances.push([existingCandId, newCandId]);
		}
	}

	function removeAlliance(removedCandId) {
		$scope.localData.alliances = _.reduce(
			$scope.localData.alliances,
			function (alliances, group) {
				if (_.includes(group, removedCandId)) {
					if (group.length > 2) {
						_.pull(group, removedCandId);
						alliances.push(group);
					}
				} else {
					alliances.push(group);
				}
				return alliances;
			},
			[],
		);
	}

	function addChildToParent(parent, child) {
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
			extraDataType: contestConstants.listsAndCandidates.children.TYPE,
			attributeExtraDataValues: extraDataValues,
		};

		if (child) {
			baseChild.attributeExtraDataValues[0].text =
				child.attributeExtraDataValues[0].text;
			createNewAlliance(child.id, baseChild.id);
		}

		_.each($scope.data, function (entity, index) {
			var list = _.find(entity.attributes, {id: parent.id});

			if (list) {
				if (!list.children) {
					list.children = [];
				}

				// On new alliance added, copy existing name only to first translation
				if (child && index > 0) {
					baseChild.attributeExtraDataValues[0].text = '';
				}

				list.children.push(angular.copy(baseChild));
			}
		});
	}

	function hasAllianceInList(candidate, list) {
		var idsInList = _.flatMap(list.children, function (child) {
			return child.id;
		});
		return _.reduce(
			$scope.localData.alliances,
			function (found, group) {
				if (
					_.includes(group, candidate.id) &&
					_.intersection(group, idsInList).length > 0
				) {
					return true;
				}
				return found;
			},
			false,
		);
	}

	/**
	 * Adding a children in a parent for a contest
	 * @action
	 */
	$scope.addChildren = function (parent) {
		addChildToParent(parent);
	};

	function candidatesDialogController(
		$scope,
		selectedList,
		lists,
		addChildToParent,
		childrenColumns,
	) {
		$scope.selectedList = selectedList;
		$scope.childrenColumns = childrenColumns;
		$scope.lists = filterValidLists(selectedList, lists);

		var list;

		function filterValidLists(destList, lists) {
			return _.reduce(
				lists,
				function (filteredList, rawList) {
					if (rawList !== destList) {
						list = angular.copy(rawList);
						list.children = _.filter(list.children, function (child) {
							return filterValidCandidates(selectedList, child);
						});

						if (list.children.length > 0) {
							filteredList.push(list);
						}
					}
					return filteredList;
				},
				[],
			);
		}

		function filterValidCandidates(destList, candidate) {
			return (
				!hasAllianceInList(candidate, destList) &&
				candidate.alias && candidate.attributeExtraDataValues[0].text
			);
		}

		$scope.addCandidateAlliance = function (candidate, list) {
			addChildToParent(list, candidate);
			$scope.cancel();
		};

		$scope.cancel = function () {
			helpers.modal.cancel();
		};
	}

	function getListNameFromChildId(childId) {
		var list = _.filter($scope.data[$scope.idiom].attributes, function (list) {
			return _.filter(list.children, {id: childId}).length > 0;
		});
		return list.length > 0 ? list[0].attributeExtraDataValues[0].text : '';
	}

	$scope.getOtherListsCandIsPresent = function (candidate) {
		var listName;
		return _.reduce(
			$scope.localData.alliances,
			function (listsPresent, group) {
				if (_.includes(group, candidate.id)) {
					_.each(group, function (attrId) {
						if (candidate.id !== attrId) {
							listName = getListNameFromChildId(attrId);
							if (!_.includes(listsPresent, listName)) {
								listsPresent.push(listName);
							}
						}
					});
				}
				return listsPresent;
			},
			[],
		);
	};

	/**
	 * Add existing candidate function
	 */
	$scope.openAlliancesDialog = function (selectedList, lists, ev) {
		modal
			.show({
				parent: angular.element(document.body),
				templateUrl: 'app/templates/candidatesDialog.html',
				clickOutsideToClose: false,
				escapeToClose: true,
				targetEvent: ev,
				locals: {
					selectedList: selectedList,
					lists: lists,
					addChildToParent: addChildToParent,
					childrenColumns: $scope.localData.childrenColumns[$scope.idiom],
				},
				controller: candidatesDialogController,
			})
			.then(function (dialogResponse) {
				//console.log(dialogResponse);
			});
	};

	/**
	 * Remove children in a parent for a contest
	 * @action
	 */
	$scope.removeChildren = function (item, parent) {
		if (item) {
			if (parent.id) {
				var list;
				_.each($scope.data, function (contest) {
					list = _.find(contest.attributes, {id: parent.id});
					if (list) {
						_.remove(list.children, {id: item.id});
					}
				});
			} else {
				_.remove(parent.children, item);
			}
			verifyAllAliases();
			removeAlliance(item.id);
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
