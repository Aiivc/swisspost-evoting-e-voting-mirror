/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$rootScope,
	$stateParams,
	navigation,
	Ballot,
	ballotService,
	modal,
	toast,
	breadcrumb,
	gettext,
	translationService,
) {
	'use strict';

	var _ = require('lodash');

	$scope.errors = {};
	$scope.creating = !$stateParams.ballot || $stateParams.ballot === 'new';
	$scope.isLoading = false;
	$scope.newBallotPlaceholder = gettext('New ballot');
	$scope.contestAddFromListButtonEnabled = false;
	$scope.ballotBoxAddFromListButtonEnabled = false;
	$scope.data = {};

	var ballotErrors = {
		'entity.not.found': gettext('Ballot not found.'),
		'ballot.cannot.update.locked': gettext('Ballot is already locked'),
		'ballot.cannot.delete.locked': gettext(
			'Cannot delete Ballot because it is locked.',
		),
		'ballot.cannot.delete.locked.ballotBoxes': gettext(
			'Cannot delete ballot because it is bound to locked ballot boxes.',
		),
		'ballot.cannot.lock.not.bound.to.any.locked.contest': gettext(
			'Cannot lock ballot without at least one related locked contest.',
		),
	};

	var checkContestListButton = function () {
		Ballot.getContests(
			{
				electionEventId: $stateParams.electionEventId,
				excludedContestIds: _.map($scope.data.boundContests, 'resourceId'),
			},
			function (data) {
				$scope.contestAddFromListButtonEnabled = data.entities.length > 0;
			},
		);
	};

	var checkBallotBoxesListButton = function () {
		Ballot.getBallotBoxes(
			{
				ballotId: $stateParams.ballot,
				excludedBallotBoxIds: _.map($scope.data.boundBallotBoxes, 'resourceId'),
			},
			function (data) {
				$scope.ballotBoxAddFromListButtonEnabled = data.entities.length > 0;
			},
		);
	};

	var getBallot = function () {
		Ballot.get(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'id',
				value: $stateParams.ballot,
			},
			function (data) {
				if (data.entities) {
					$scope.data = data.entities[0];
					navigation.saveStateData({
						ballot: data.entities[0].resourceId,
					});
					checkContestListButton();
					checkBallotBoxesListButton();
				}
			},
		);
	};

	var lockBallot = function (idsToLock) {
		Ballot.update(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'lock',
			},
			{
				idsToLock: idsToLock,
			},
			function () {
				getBallot();
				toast.show(translationService.gettext('Ballot locked.'));
			},
			function (err) {
				if (err.data.errors) {
					if (err.data.numberOfEntitiesNotFound > 0) {
						navigation.goBack('ballot-list', {
							electionEventId: $stateParams.electionEventId,
						});
						toast.simple(
							translationService.gettext('Ballot no longer exists.'),
							translationService.gettext('OK'),
						);
					} else if (err.data.numberOfEntitiesNotReady > 0) {
						toast.simple(
							translationService.gettext(
								'Ballot not locked. Please make sure that you have added at least one contest and all related contests are locked.',
							),
							translationService.gettext('OK'),
						);
					} else {
						toast.show(translationService.gettext('Error locking Ballot.'));
					}
				}
			},
		);
	};

	if ($scope.creating) {
		$scope.data.questions = {};
		$scope.data.title = '';
		$scope.data.alias = '';
		$scope.data.description = '';
	} else {
		getBallot();
	}

	$scope.ac = {
		noCache: true,
		selected: null,
		searchText: '',
		search: function (text) {
			if (!text) {
				return [];
			} else {
				text = text.toLowerCase();
				return $scope.data.allVotations
					.filter(function (x) {
						return (
							x.title.toLowerCase().indexOf(text) >= 0 &&
							!_.find($scope.data.boundContests, {
								resourceId: x.resourceId,
							})
						);
					})
					.map(function (x) {
						return {
							value: x.resourceId,
							display: x.title,
						};
					});
			}
		},
	};

	var renumber = function (collection) {
		var seq = 0,
			increment = 1;

		collection = _.sortBy(collection, 'seq');
		_.each(collection, function (x) {
			x.seq = seq;
			seq += increment;
		});
	};

	var handleErrors = function (errors, defaultMessage) {
		if (errors[0].code === 'entity.not.found') {
			$scope.aform.$setPristine();
			toast.simple(gettext('Ballot no longer exists.'), gettext('OK'));
			navigation.goBack('ballot-list', {
				electionEventId: $stateParams.electionEventId,
			});
		} else if (ballotErrors[errors[0].code]) {
			toast.show(ballotErrors[errors[0].code]);
			getBallot();
		} else {
			toast.simple(defaultMessage);
		}
	};

	var updateBallot = function (lock) {
		var udpdateBallotEntity = {
			title: $scope.data.title,
			alias: $scope.data.alias,
			description: $scope.data.description,
			boundContestIds: _.map($scope.data.boundContests, 'resourceId'),
			boundBallotBoxIds: _.map($scope.data.boundBallotBoxes, 'resourceId'),
		};

		Ballot.update(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'id',
				value: $stateParams.ballot,
			},
			udpdateBallotEntity,
			function (data) {
				$scope.isLoading = false;
				if (lock) {
					lockBallot(lock);
				} else {
					if (data.entities) {
						$scope.data = data.entities[0];
						//re-render a few fields to remove whitspaces
						$scope.aform.title.$render();
						$scope.aform.alias.$render();
						$scope.aform.description.$render();
					}
					checkContestListButton();
					checkBallotBoxesListButton();
					toast.show(gettext('Ballot updated successfully.'));
				}
				$scope.aform.$setPristine();
			},
			function (err) {
				$scope.isLoading = false;
				handleErrors(
					err.data.errors,
					gettext(
						'Error saving Ballot.' +
						(htmlTagsError(err.data.errors) >= 0
							? ' ' + gettext('No HTML tags allowed.')
							: ''),
					),
				);
			},
		);
	};

	$scope.list = {
		title: gettext('Ballots'),
		href: breadcrumb.parentLink('ballot-list'),
	};

	$scope.moveUp = function (item, collection) {
		item.seq -= 1;
		renumber(collection);
	};
	$scope.moveDown = function (item, collection) {
		item.seq += 1;
		renumber(collection);
	};

	$scope.addVotation = function (selectedItem) {
		if (selectedItem && selectedItem.value) {
			var votation = _.find($scope.data.allVotations, {
				resourceId: selectedItem.value,
			});
			if (votation) {
				if (
					_.find($scope.data.boundContests, {
						resourceId: votation.resourceId,
					})
				) {
					toast.show(gettext('Duplicates found'));
				} else {
					$scope.data.boundContests.push(votation);
					$scope.ac.selected = null;
					$scope.ac.searchText = '';
					renumber($scope.data.boundContests);
				}
			}
		}
	};

	$scope.removeVotation = function (votation) {
		if (votation && votation.resourceId) {
			_.remove($scope.data.boundContests, {
				resourceId: votation.resourceId,
			});
			checkContestListButton();
			$scope.aform.$setDirty();
		}
	};

	$scope.removeBallotBox = function (bb) {
		if (bb && bb.resourceId) {
			_.remove($scope.data.boundBallotBoxes, {
				resourceId: bb.resourceId,
			});
			checkBallotBoxesListButton();
			$scope.aform.$setDirty();
		}
	};

	$scope.getTitle = function () {
		var title = $scope.data.title.trim();
		return title.length > 0 ? title : '';
	};

	$scope.save = function () {
		$scope.errors = {};

		if ($scope.aform.$valid) {
			$scope.isLoading = true;

			if ($scope.creating) {
				var newBallot = new Ballot();

				newBallot.title = $scope.data.title;
				newBallot.alias = $scope.data.alias;
				newBallot.description = $scope.data.description;

				newBallot
					.$save({
						electionEventId: $stateParams.electionEventId,
					})
					.then(
						function (data) {
							$scope.aform.$setPristine();
							checkContestListButton();
							if (data.id) {
								navigation.goTo(
									'ballot-edit',
									{
										electionEventId: data.electionEventId,
										ballot: data.id,
									},
									true,
								);
							} else {
								navigation.goBack('ballot-list');
							}
							$scope.isLoading = false;
							toast.show(gettext('Ballot saved.'));
						},
						function (err) {
							$scope.isLoading = false;
							if (htmlTagsError(err.data.errors) >= 0) {
								toast.show(gettext('No HTML tags allowed.'));
							} else {
								toast.show(gettext('Error saving Ballot.'));
							}
						},
					);
			} else {
				updateBallot();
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

	function htmlTagsError(errorsArray) {
		return _.findIndex(errorsArray, function (item) {
			return _.includes(item.code, 'htmlTags');
		});
	}

	function votationListController($scope, modal) {
		$scope.entity = {
			parentTitle: gettext('Ballot'),
			bindingTitle: gettext('Contest'),
		};
		$scope.cancel = function () {
			modal.cancel();
		};
		$scope.add = function (boundContests) {
			modal.hide(boundContests);
		};
		$scope.listView = {
			resource: Ballot.getContests,
			filters: {
				electionEventId: $stateParams.electionEventId,
				excludedContestIds: _.map($scope.data.boundContests, 'resourceId'),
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

	function ballotBoxListController($scope, modal) {
		$scope.entity = {
			parentTitle: gettext('Ballot'),
			bindingTitle: gettext('Ballot Box'),
		};
		$scope.cancel = function () {
			modal.cancel();
		};
		$scope.add = function (boundBallotBoxes) {
			modal.hide(boundBallotBoxes);
		};
		$scope.listView = {
			resource: Ballot.getBallotBoxes,
			filters: {
				ballotId: $stateParams.ballot,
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

	$scope.contestAddFromTheList = function (ev) {
		modal
			.show({
				templateUrl: 'app/templates/bindingsDialog.html',
				scope: $scope,
				clickOutsideToClose: true,
				escapeToClose: true,
				preserveScope: true,
				targetEvent: ev,
				controller: votationListController,
			})
			.then(function (boundContests) {
				if (boundContests.length > 0) {
					$scope.aform.$setDirty();
					$scope.data.boundContests = _.union(
						$scope.data.boundContests,
						boundContests,
					);
					checkContestListButton();
				}
			});
	};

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
					checkBallotBoxesListButton();
				}
			});
	};

	$scope.delete = function (event) {
		var idsToRemove = [$scope.data.resourceId];
		Ballot.hasBindings(
			{
				electionEventId: $stateParams.electionEventId,
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage = translationService.gettext(
					'Do you really want to delete this ballot?',
				);
				if (data.hasBindings) {
					var bindingsWaring = translationService.getString(
						translationService.gettext(
							'This ballot is connected to one or more entities.',
						),
					);
					warningMessage = translationService.getString(
						translationService.gettext('Do you really want to delete it?'),
					);
					warningMessage = bindingsWaring + ' ' + warningMessage;
				}
				var confirm = modal.confirm(
					translationService.gettext('Delete ballot'),
					warningMessage,
					event,
				);
				modal.show(confirm).then(
					function () {
						var idsToRemove = [$scope.data.resourceId];
						ballotService
							.remove($stateParams.electionEventId, idsToRemove)
							.then(
								function () {
									$scope.aform.$setPristine();
									toast.show(translationService.gettext('Ballot deleted'));
									navigation.goBack('ballot-list', {
										electionEventId: $stateParams.electionEventId,
									});
								},
								function (err) {
									if (err.data.errors) {
										if (ballotErrors[err.data.errors[0].code]) {
											toast.show(ballotErrors[err.data.errors[0].code]);
											getBallot();
										} else {
											toast.show(
												translationService.gettext('Error deleting Ballot.'),
											);
										}
									}
								},
							);
					},
					function () {
						// do nothing
					},
				);
			},
		);
	};

	$scope.lock = function (event) {
		var idsToLock = [$scope.data.resourceId];

		if ($scope.aform.$dirty) {
			var confirm = modal.custom(
				translationService.gettext('Unsaved Changes'),
				translationService.gettext(
					'Do you really want to save and lock this ballot?',
				),
				translationService.gettext('Save and lock'),
				event,
			);
			modal.show(confirm).then(
				function () {
					updateBallot(idsToLock);
				},
				function () {
					// do nothing
				},
			);
		} else {
			updateBallot(idsToLock);
		}
	};
};
