/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$rootScope,
	$stateParams,
	navigation,
	Resources,
	votingCardSetService,
	modal,
	toast,
	breadcrumb,
	gettext,
) {
	'use strict';

	var _ = require('lodash');

	$scope.errors = {};
	$scope.creating =
		!$stateParams.votingCardSet || $stateParams.votingCardSet === 'new';
	$scope.isLoading = false;
	$scope.newVotingCardSetPlaceholder = gettext('New voting card set');
	$scope.ballotBoxAddFromListButtonEnabled = false;
	$scope.data = {};
	$scope.ballotBoxAC = {
		noCache: true,
		isDisabled: false,
		selectedBallotBox: null,
		autoSelect: true,
		selectOnMatch: true,
		searchText: null,
	};

	var votingCardSetErrors = {
		'votingCardSet.requestedVotingCardsNumber.tooBig': gettext(
			'Number of Voting Cards value is too big.',
		),
		'votingCardSet.requestedVotingCardsNumber.notNumber': gettext(
			'Number of Voting Cards value is not a number.',
		),
		'votingCardSet.requestedVotingCardsNumber.notPositive': gettext(
			'Number of Voting Cards must be a positive value.',
		),
		'votingCardSet.requestedVotingCardsNumber.empty': gettext(
			'Number of Voting Cards field is empty',
		),
		'votingCardSet.title.htmlTags': gettext(
			'Error saving voting card set. No HTML tags allowed.',
		),
		'votingCardSet.cannot.update.locked': gettext(
			'Voting card set is already locked',
		),
		'votingCardSet.cannot.delete.locked': gettext(
			'Cannot delete voting card set because it is locked.',
		),
		'entity.not.found': gettext('Voting card set not found.'),
	};

	var translate = function (input) {
		return votingCardSetErrors[input] ? votingCardSetErrors[input] : null;
	};

	var getAllBallotBoxes = function () {
		Resources.BallotBox.get(
			{
				electionEventId: $stateParams.electionEventId,
				size: 9999,
			},
			function (data) {
				if (data.entities) {
					$scope.data.allBallotBoxes = data.entities.map(function (x) {
						return {
							value: x.resourceId,
							display: x.title,
						};
					});
				} else {
					$scope.ballotBoxAC.isDisabled = true;
				}
			},
			function () {
				$scope.ballotBoxAC.isDisabled = true;
			},
		);
	};

	function htmlTagsError(errorsArray) {
		return _.findIndex(errorsArray, function (item) {
			return _.includes(item.code, 'htmlTags');
		});
	}

	var getVotingCardSet = function () {
		Resources.VotingCardSet.get(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'id',
				value: $stateParams.votingCardSet,
			},
			function (data) {
				if (data.entities) {
					$scope.data = data.entities[0];
					if ($scope.data.boundBallotBox) {
						$scope.ballotBoxAC.selectedBallotBox = {
							display: $scope.data.boundBallotBox.title,
							value: $scope.data.boundBallotBox.resourceId,
						};
					}
					getAllBallotBoxes();
					navigation.saveStateData({
						votingCardSet: data.entities[0].resourceId,
					});
					$scope.aform.$setPristine();
				}
			},
		);
	};

	if ($scope.creating) {
		$scope.data.title = '';
		$scope.data.alias = '';
		$scope.data.description = '';
	} else {
		getVotingCardSet();
	}

	$scope.searchBallotBox = function (query) {
		var results = query
			? $scope.data.allBallotBoxes.filter(createFilterFor(query))
			: $scope.data.allBallotBoxes;
		return results;
	};

	function createFilterFor(query) {
		var lowercaseQuery = angular.lowercase(query);
		return function (item) {
			return angular.lowercase(item.display).indexOf(lowercaseQuery) >= 0;
		};
	}

	var renumber = function (collection) {
		var seq = 0,
			increment = 1;

		collection = _.sortBy(collection, 'seq');
		_.each(collection, function (x) {
			x.seq = seq;
			seq += increment;
		});
	};

	$scope.list = {
		title: gettext('Voting Card Sets'),
		href: breadcrumb.parentLink('voting-card-set-list'),
	};

	$scope.moveUp = function (item, collection) {
		item.seq -= 1;
		renumber(collection);
	};
	$scope.moveDown = function (item, collection) {
		item.seq += 1;
		renumber(collection);
	};

	$scope.removeBallotBox = function (bb) {
		if (bb && bb.resourceId) {
			_.remove($scope.data.boundBallotBoxes, {
				resourceId: bb.resourceId,
			});
			$scope.aform.$setDirty();
		}
	};

	$scope.getTitle = function () {
		var title = $scope.data.title.trim();
		return title.length > 0 ? title : gettext('(No title)');
	};

	var handleErrors = function (errors, defaultMessage) {
		if (errors[0].code === 'entity.not.found') {
			$scope.aform.$setPristine();
			toast.simple(gettext('Voting card set no longer exists.'), gettext('OK'));
			navigation.goBack('voting-card-set-list', {
				electionEventId: $stateParams.electionEventId,
			});
		} else if (votingCardSetErrors[errors[0].code]) {
			toast.show(votingCardSetErrors[errors[0].code]);
			getVotingCardSet();
		} else {
			toast.show(defaultMessage);
		}
		$rootScope.$broadcast('errorFound');
	};

	var lockVotingCardSet = function (idsToLock) {
		Resources.VotingCardSet.update(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'lock',
			},
			{
				idsToLock: idsToLock,
			},
			function () {
				getVotingCardSet();
				toast.show(gettext('Voting card set locked.'));
			},
			function (err) {
				if (err.data.errors) {
					if (err.data.numberOfEntitiesNotFound > 0) {
						navigation.goBack('voting-card-set-list', {
							electionEventId: $stateParams.electionEventId,
						});
						toast.simple(
							gettext('Voting card set no longer exists.'),
							gettext('OK'),
						);
					} else if (err.data.errors.length > 0) {
						if (
							_.find(
								err.data.errors,
								'code',
								'cannot.lock.votingCardSet.without.locked.bound.ballotBox',
							)
						) {
							toast.show(
								gettext(
									'Unable to lock Voting Card Set without a locked Ballot Box',
								),
							);
						}
					} else {
						toast.show(gettext('Error locking Voting Card Set'));
					}
				}
			},
		);
	};

	var updateVotingCardSet = function (lock) {
		var updateVotingCardSet = {
			title: $scope.data.title,
			alias: $scope.data.alias,
			description: $scope.data.description,
			requestedVotingCardsNumber: $scope.data.requestedVotingCardsNumber,
			boundBallotBoxId: $scope.ballotBoxAC.selectedBallotBox
				? $scope.ballotBoxAC.selectedBallotBox.value
				: null,
		};

		Resources.VotingCardSet.update(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'id',
				value: $stateParams.votingCardSet,
			},
			updateVotingCardSet,
			function (data) {
				$scope.isLoading = false;
				if (lock) {
					lockVotingCardSet(lock);
				} else {
					if (data.entities) {
						$scope.data = data.entities[0];
						$scope.aform.title.$render();
						$scope.aform.alias.$render();
						$scope.aform.description.$render();
						$scope.aform.requestedVotingCardNumber.$render();
					}
					getAllBallotBoxes();
					toast.show(gettext('Voting card set updated successfully.'));
				}
				$scope.aform.$setPristine();
				getAllBallotBoxes();
			},
			function (err) {
				$scope.isLoading = false;
				if (err.data.errors) {
					handleErrors(
						err.data.errors,
						gettext(
							'Error saving voting card set.' +
							(htmlTagsError(err.data.errors) >= 0
								? ' ' + gettext('No HTML tags allowed.')
								: ''),
						),
					);
				}
			},
		);
	};

	$scope.save = function () {
		if ($scope.aform.$valid) {
			$scope.isLoading = true;

			if ($scope.creating) {
				var newVotingCardSet = new Resources.VotingCardSet();

				newVotingCardSet.title = $scope.data.title;
				newVotingCardSet.alias = $scope.data.alias;
				newVotingCardSet.description = $scope.data.description;
				newVotingCardSet.requestedVotingCardsNumber =
					$scope.data.requestedVotingCardsNumber;

				newVotingCardSet
					.$save({
						electionEventId: $stateParams.electionEventId,
					})
					.then(
						function (data) {
							$scope.aform.$setPristine();
							if (data.id) {
								navigation.goTo(
									'voting-card-set-edit',
									{
										electionEventId: data.electionEventId,
										votingCardSet: data.id,
									},
									true,
								);
							} else {
								navigation.goBack('voting-card-set-list');
							}
							$scope.isLoading = false;
							toast.show(gettext('Voting card set saved.'));
						},
						function (err) {
							if (err.data.errors) {
								angular.forEach(err.data.errors, function (value) {
									toast.show(
										translate(value.code)
											? translate(value.code)
											: translate('default'),
									);
								});
							} else {
								if (htmlTagsError(err.data.errors) >= 0) {
									toast.show(gettext('No HTML tags allowed.'));
								} else {
									toast.show(gettext('Error saving voting card set.'));
								}
							}
							$scope.isLoading = false;
						},
					);
			} else {
				updateVotingCardSet();
			}
		} else {
			$scope.isLoading = false;
			$rootScope.$broadcast('errorFound');
		}
	};

	$scope.unbind = function (item, collection) {
		_.remove(collection, item);
		$scope.aform.$setDirty();
	};

	function ballotBoxListController($scope, modal) {
		$scope.entity = {
			parentTitle: gettext('Voting Card Set'),
			bindingTitle: gettext('Ballot Box'),
		};
		$scope.cancel = function () {
			modal.cancel();
		};
		$scope.add = function (boundBallotBoxes) {
			modal.hide(boundBallotBoxes);
		};
		$scope.listView = {
			resource: Resources.VotingCardSet.getBallotBoxes,
			filters: {
				votingCardSetId: $stateParams.votingCardSet,
				excludedBallotBoxIds: _.map($scope.data.boundBallotBoxes, 'resourceId'),
			},
			columns: [
				{
					name: 'title',
					header: gettext('Title'),
				},
				{
					name: 'alias',
					header: gettext('Alias'),
				},
				{
					name: 'status',
					header: gettext('Status'),
					template: '<span>{{item.status | translate}}</span>',
				},
			],
			skipNavigation: true,
		};
	}

	$scope.ballotBoxAddFromTheList = function (ev) {
		modal
			.show({
				templateUrl: 'app/templates/bindingsDialog.html',
				scope: $scope,
				clickOutsideToClose: true,
				escapeToClose: true,
				preserveScope: true,
				targetEvent: ev,
				controller: ballotBoxListController,
			})
			.then(function (boundBallotBoxes) {
				if (boundBallotBoxes.length > 0) {
					$scope.aform.$setDirty();
					$scope.data.boundBallotBoxes = _.union(
						$scope.data.boundBallotBoxes,
						boundBallotBoxes,
					);
				}
			});
	};

	$scope.delete = function (event) {
		var confirm = modal.confirm(
			gettext('Delete voting card set'),
			gettext('Do you really want to delete this voting card set?'),
			event,
		);
		modal.show(confirm).then(
			function () {
				var idsToRemove = [$scope.data.resourceId];
				votingCardSetService
					.remove($stateParams.electionEventId, idsToRemove)
					.then(
						function () {
							toast.show(gettext('Voting card set deleted'));
							$scope.aform.$setPristine();
							navigation.goBack('voting-card-set-list', {
								electionEventId: $stateParams.electionEventId,
							});
						},
						function (err) {
							if (err.data.errors) {
								handleErrors(
									err.data.errors,
									gettext('Error deleting voting card set.'),
								);
							}
						},
					);
			},
			function () {
				// do nothing
			},
		);
	};

	$scope.lock = function (event) {
		var idsToLock = [$scope.data.resourceId];

		if ($scope.aform.$dirty) {
			var confirm = modal.custom(
				gettext('Unsaved Changes'),
				gettext('Do you really want to save and lock this voting card set?'),
				gettext('Save and lock'),
				event,
			);
			modal.show(confirm).then(
				function () {
					updateVotingCardSet(idsToLock);
				},
				function () {
					// do nothing
				},
			);
		} else {
			updateVotingCardSet(idsToLock);
		}
	};
};
