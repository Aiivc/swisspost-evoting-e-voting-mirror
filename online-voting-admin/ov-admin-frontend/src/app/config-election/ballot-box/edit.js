/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
var moment = require('moment');
var _ = require('lodash');

var errorFields = {
	'dateFrom.datePart': 'dateFrom',
	'dateFrom.timePart': 'timeFrom',
	BallotBoxDateTo: 'dateTo',
	ballotBoxGracePeriod: 'gracePeriod',
};

module.exports = function (
	$scope,
	$timeout,
	$stateParams,
	toast,
	modal,
	navigation,
	breadcrumb,
	ballotBoxService,
	ElectionEvent,
	gettext,
	translationService,
) {
	'use strict';

	$scope.errors = {};
	$scope.creating = !$stateParams.ballotBox || $stateParams.ballotBox === 'new';
	$scope.electionEventId = {};
	$scope.isLoading = false;
	$scope.newBallotPlaceholder = gettext('New Ballot Box');
	$scope.timeZones = {};
	$scope.ballotAC = {
		noCache: true,
		isDisabled: false,
		selectedBallot: null,
		autoSelect: true,
		selectOnMatch: true,
		searchText: null,
	};
	$scope.electoralAuthorityAC = {
		noCache: true,
		isDisabled: false,
		selectedBallot: null,
		autoSelect: true,
		selectOnMatch: true,
		searchText: null,
	};
	$scope.votingCardSetAddFromListButtonEnabled = false;
	$scope.data = {
		title: '',
		alias: '',
		description: '',
		dateFrom: null,
		timeFrom: null,
		dateTo: null,
		timeTo: null,
		timeZone: null,
		test: false,
		allBallots: [],
	};

	var ballotBoxErrors = {
		'ballotBox.cannot.update.locked': gettext('Ballot Box is already locked'),
		'ballotBox.cannot.delete.locked': gettext(
			'Cannot delete Ballot Box because it is locked.',
		),
		'ballotBox.cannot.delete.locked.votingCardSets': gettext(
			'Cannot delete Ballot Box because it is bound to locked voting card sets.',
		),
	};

	function getBallotBox() {
		ballotBoxService.BallotBox.get(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'id',
				value: $stateParams.ballotBox,
			},
			function (data) {
				if (data.entities) {
					$scope.data = data.entities[0];
					if ($scope.data.boundBallot) {
						$scope.ballotAC.selectedBallot = {
							display: $scope.data.boundBallot.title,
							value: $scope.data.boundBallot.resourceId,
						};
					}
					if ($scope.data.boundElectoralAuthority) {
						$scope.electoralAuthorityAC.selectedElectoralAuthority = {
							display: $scope.data.boundElectoralAuthority.title,
							value: $scope.data.boundElectoralAuthority.resourceId,
						};
					}
					getElectionEvent($scope.creating);
					checkVotingCardSetsListButton();
					navigation.saveStateData({
						electionEventId: data.entities[0].resourceId,
					});
					$scope.aform.$setPristine();
				}
			},
		);
	}

	function htmlTagsError(errorsArray) {
		return _.findIndex(errorsArray, function (item) {
			return _.includes(item.code, 'htmlTags');
		});
	}

	function getAllBallots() {
		ballotBoxService.ballot.get(
			{
				electionEventId: $stateParams.electionEventId,
				size: 9999,
			},
			function (data) {
				if (data.entities) {
					$scope.data.allBallots = data.entities.map(function (x) {
						return {
							value: x.resourceId,
							display: x.title,
						};
					});
				} else {
					$scope.ballotAC.isDisabled = true;
				}
			},
			function () {
				$scope.ballotAC.isDisabled = true;
			},
		);
	}

	function getAllElectoralAuthorities() {
		ballotBoxService.electoralAuthority.get(
			{
				electionEventId: $stateParams.electionEventId,
				size: 9999,
			},
			function (data) {
				if (data.entities) {
					$scope.data.allElectoralAuthorities = data.entities.map(function (x) {
						return {
							value: x.resourceId,
							display: x.title,
						};
					});
				} else {
					$scope.electoralAuthorityAC.isDisabled = true;
				}
			},
			function () {
				$scope.electoralAuthorityAC.isDisabled = true;
			},
		);
	}

	function getElectionEvent(creating) {
		ElectionEvent.get(
			{
				fieldName: 'id',
				id: $stateParams.electionEventId,
			},
			function (data) {
				if (data.entities) {
					$scope.electionEventId = data.entities[0];
					$scope.electionEventId.dateFromFull =
						$scope.electionEventId.dateFrom +
						' ' +
						$scope.electionEventId.timeFrom;
					$scope.electionEventId.dateToFull =
						$scope.electionEventId.dateTo + ' ' + $scope.electionEventId.timeTo;
					if (creating) {
						$scope.data.dateFrom = $scope.electionEventId.dateFrom;
						$scope.data.timeFrom = $scope.electionEventId.timeFrom;
						$scope.data.gracePeriod = $scope.electionEventId.gracePeriod;
						$scope.data.dateTo = $scope.electionEventId.dateTo;
						$scope.data.timeTo = $scope.electionEventId.timeTo;
						$scope.aform.$setPristine();
						$scope.aform.$setUntouched();
					} else {
						getAllBallots();
						getAllElectoralAuthorities();
					}
				}
			},
		);
	}

	function checkVotingCardSetsListButton() {
		ballotBoxService.BallotBox.getVotingCardSets(
			{
				ballotBoxId: $stateParams.ballotBox,
				excludedVotingCardSetIds: _.map(
					$scope.data.boundVotingCardSets,
					'resourceId',
				),
			},
			function (data) {
				$scope.votingCardSetAddFromListButtonEnabled = data.entities.length > 0;
			},
		);
	}

	if (!$scope.creating) {
		getBallotBox();
	} else {
		getElectionEvent($scope.creating);
	}

	$scope.searchBallot = function (query) {
		var results = query
			? $scope.data.allBallots.filter(createFilterFor(query))
			: $scope.data.allBallots;
		return results;
	};

	$scope.searchElectoralAuthority = function (query) {
		var results = query
			? $scope.data.allElectoralAuthorities.filter(createFilterFor(query))
			: $scope.data.allElectoralAuthorities;
		return results;
	};

	function createFilterFor(query) {
		var lowercaseQuery = angular.lowercase(query);

		return function (item) {
			return angular.lowercase(item.display).indexOf(lowercaseQuery) >= 0;
		};
	}

	var showBallotBoxErrors = function (err) {
		// Set all date/time fields to valid
		angular.forEach(errorFields, function (field) {
			$scope.aform[field].$setValidity('electionEventDateFrom', true);
			$scope.aform[field].$setValidity('electionEventDateTo', true);
			$scope.aform[field].$setValidity('electionEventGracePeriod', true);
		});

		// Apply backend errors
		angular.forEach(err, function (value) {
			if (
				(_.includes(value.field, 'DateFrom') ||
					_.includes(value.field, 'DateTo')) &&
				errorFields[value.field]
			) {
				$scope.aform[errorFields[value.field]].$setValidity(value.code, false);
				$scope.aform[errorFields[value.field]].$setDirty();
				var dateToFromError = _.filter(err, {field: 'ElectionDateTo'});
				if (dateToFromError) {
					// discard weird TZ that just messes formatting:
					var dt = dateToFromError[0].code.replace('+0000', '');
					$scope.electionEventDateTo = moment(dt).format('DD/MM/YYYY HH:mm');
				}
			} else if (
				_.includes(value.field, 'ballotBoxGracePeriod') &&
				errorFields[value.field]
			) {
				$scope.aform[errorFields[value.field]].$setValidity(value.code, false);
				$scope.aform[errorFields[value.field]].$setDirty();
				$scope.electionEventGracePeriod = _.filter(err, {
					field: 'electionEventGracePeriod',
				})[0].code;
			} else if (ballotBoxErrors[value.code]) {
				toast.show(ballotBoxErrors[value.code]);
				getBallotBox();
			} else if (value.field !== 'ElectionDateTo') {
				if (htmlTagsError(err) >= 0) {
					toast.show(gettext('No HTML tags allowed.'));
				} else {
					toast.show(gettext('Error saving Ballot Box.'));
				}
				$scope.$broadcast('errorFound');
			}
		});
	};

	var ignoreDateTimeValidation = function () {
		var ignoreDateFrom =
			$scope.aform.dateFrom.$error.electionEventDateFrom ||
			$scope.aform.dateFrom.$error.electionEventDateTo;
		var ignoreDateTo =
			$scope.aform.dateTo.$error.electionEventDateFrom ||
			$scope.aform.dateTo.$error['ballotBox.dateTo.after.election.dateTo'];
		var ignoreTimeFrom =
			$scope.aform.timeFrom.$error.electionEventDateFrom ||
			$scope.aform.timeFrom.$error.electionEventDateTo;
		var ignoreTimeTo =
			$scope.aform.timeTo.$error.electionEventDateFrom ||
			$scope.aform.timeTo.$error.electionEventDateTo;

		return ignoreDateFrom || ignoreDateTo || ignoreTimeFrom || ignoreTimeTo;
	};

	var ignoreGracePeriod = function () {
		return (
			$scope.aform.gracePeriod.$error.electionEventGracePeriod ||
			$scope.aform.gracePeriod.$error[
				'ballotBox.gracePeriod.longerThanElectionEventGracePeriod'
				]
		);
	};

	var lockBallotBox = function (idsToLock) {
		ballotBoxService.BallotBox.update(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'lock',
			},
			{
				idsToLock: idsToLock,
			},
			function () {
				getBallotBox();
				toast.show(gettext('Ballot Box locked.'));
			},
			function (err) {
				if (err.data.errors) {
					if (err.data.numberOfEntitiesNotFound > 0) {
						navigation.goBack('ballot-box-list', {
							electionEventId: $stateParams.electionEventId,
						});
						toast.simple(
							gettext('Ballot Box no longer exists.'),
							gettext('OK'),
						);
					} else if (err.data.errors.length > 0) {
						toast.show(
							gettext(
								'Unable to lock Ballot Box without a locked Ballot and Electoral Authority',
							),
						);
					} else {
						toast.show(gettext('Error locking Ballot Box'));
					}
				}
			},
		);
	};

	var saveNewBallotBox = function () {
		var newBallotBox = new ballotBoxService.BallotBox();

		newBallotBox.title = $scope.data.title;
		newBallotBox.alias = $scope.data.alias;
		newBallotBox.description = $scope.data.description;
		newBallotBox.dateFrom = $scope.data.dateFrom + ' ' + $scope.data.timeFrom;
		newBallotBox.dateTo = $scope.data.dateTo + ' ' + $scope.data.timeTo;
		newBallotBox.timeZone = $scope.data.timeZone;
		newBallotBox.test = $scope.data.test;
		newBallotBox.gracePeriod = $scope.data.gracePeriod;

		newBallotBox
			.$save({
				electionEventId: $stateParams.electionEventId,
			})
			.then(
				function (data) {
					$scope.aform.$setPristine();
					if (data.id) {
						navigation.goTo(
							'ballot-box-edit',
							{
								electionEventId: data.electionEventId,
								ballotBox: data.id,
							},
							true,
						);
					} else {
						navigation.goBack('ballot-box-list');
					}
					$scope.aform.$setPristine();
					$scope.aform.$setUntouched();
					$scope.isLoading = false;
					toast.show(gettext('Ballot Box saved.'));
				},
				function (errors) {
					getElectionEvent(false);
					showBallotBoxErrors(errors.data.errors);
					$timeout(function () {
						$scope.$broadcast('errorFound');
					}, 150);
					$scope.isLoading = false;
				},
			);
	};

	var updateBallotBox = function (lock) {
		var updateBallotBox = {
			title: $scope.data.title,
			alias: $scope.data.alias,
			description: $scope.data.description,
			dateFrom: $scope.data.dateFrom + ' ' + $scope.data.timeFrom,
			dateTo: $scope.data.dateTo + ' ' + $scope.data.timeTo,
			timeZone: $scope.data.timeZone,
			test: $scope.data.test,
			gracePeriod: $scope.data.gracePeriod,
			boundVotingCardSetIds: _.map(
				$scope.data.boundVotingCardSets,
				'resourceId',
			),
			boundBallotId: $scope.ballotAC.selectedBallot
				? $scope.ballotAC.selectedBallot.value
				: null,
			boundElectoralAuthorityId: $scope.electoralAuthorityAC
				.selectedElectoralAuthority
				? $scope.electoralAuthorityAC.selectedElectoralAuthority.value
				: null,
		};

		ballotBoxService.BallotBox.update(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'id',
				value: $stateParams.ballotBox,
			},
			updateBallotBox,
			function (data) {
				$scope.isLoading = false;
				if (lock) {
					lockBallotBox(lock);
				} else {
					if (data.entities) {
						$scope.data = data.entities[0];
						$scope.aform.title.$render();
						$scope.aform.alias.$render();
						$scope.aform.description.$render();
						$scope.aform.dateFrom.$render();
						$scope.aform.dateTo.$render();
						$scope.aform.timeFrom.$render();
						$scope.aform.timeTo.$render();
						$scope.aform.gracePeriod.$render();
					}
					getAllBallots();
					getAllElectoralAuthorities();
					toast.show(gettext('Ballot Box updated successfully.'));
				}
				checkVotingCardSetsListButton();
				$scope.aform.$setPristine();
				$scope.aform.$setUntouched();
			},
			function (errors) {
				$scope.isLoading = false;
				if (errors.data && errors.data.errors) {
					if (errors.data.errors[0].code === 'entity.not.found') {
						$scope.aform.$setPristine();
						toast.simple(
							gettext('Ballot Box no longer exists.'),
							gettext('OK'),
						);
						navigation.goBack('ballot-box-list', {
							electionEventId: $stateParams.electionEventId,
						});
					} else {
						showBallotBoxErrors(errors.data.errors);
						$timeout(function () {
							$scope.$broadcast('errorFound');
						}, 150);
					}
				}
			},
		);
	};

	$scope.save = function () {
		var dateFrom = moment(
			$scope.data.dateFrom + ' ' + $scope.data.timeFrom,
			'DD/MM/YYYY HH:mm',
		);
		var dateTo = moment(
			$scope.data.dateTo + ' ' + $scope.data.timeTo,
			'DD/MM/YYYY HH:mm',
		);
		var ignoreFormValidation =
			$scope.aform.$invalid &&
			ignoreDateTimeValidation() &&
			ignoreGracePeriod() &&
			$scope.aform.title.$valid;

		$scope.errors = {};

		$scope.aform.gracePeriod.$setValidity(
			'ballotBox.gracePeriod.longerThanElectionEventGracePeriod',
			true,
		);

		if ($scope.data.dateTo && $scope.data.dateFrom) {
			var dateValidity =
				moment(dateTo).isAfter(dateFrom) && !moment(dateTo).isSame(dateFrom);
			$scope.aform.dateTo.$setValidity('date', dateValidity);
			if (!dateValidity) {
				$scope.aform.dateTo.$setDirty();
			}
		}
		$scope.aform.timezone.$setDirty();

		if ($scope.aform.$valid || ignoreFormValidation) {
			$scope.isLoading = true;

			if ($scope.creating) {
				saveNewBallotBox();
			} else {
				getElectionEvent();
				updateBallotBox();
			}
		} else {
			$scope.isLoading = false;
			$scope.$broadcast('errorFound');
		}
	};

	$scope.showCleansingReportDetails = function (ev) {
		modal.show({
			templateUrl: 'app/templates/cleansingDialog.html',
			targetEvent: ev,
		});
	};

	$scope.delete = function (event) {
		var idsToRemove = [$scope.data.resourceId];
		ballotBoxService.BallotBox.hasBindings(
			{
				electionEventId: $stateParams.electionEventId,
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage = translationService.gettext(
					'Do you really want to delete this Ballot Box?',
				);
				if (data.hasBindings) {
					var bindingsWaring = translationService.getString(
						translationService.gettext(
							'This Ballot Box is connected to one or more entities.',
						),
					);
					warningMessage = translationService.getString(
						translationService.gettext('Do you really want to delete it?'),
					);
					warningMessage = bindingsWaring + ' ' + warningMessage;
				}
				var confirm = modal.confirm(
					translationService.gettext('Delete Ballot Box'),
					warningMessage,
					event,
				);
				modal.show(confirm).then(
					function () {
						var idsToRemove = [$scope.data.resourceId];
						ballotBoxService
							.remove($stateParams.electionEventId, idsToRemove)
							.then(
								function () {
									$scope.aform.$setPristine();
									toast.show(translationService.gettext('Ballot Box deleted'));
									navigation.goBack('ballot-box-list', {
										electionEventId: $stateParams.electionEventId,
									});
								},
								function (err) {
									if (err.data.errors) {
										if (ballotBoxErrors[err.data.errors[0].code]) {
											toast.show(ballotBoxErrors[err.data.errors[0].code]);
											getBallotBox();
										} else {
											toast.show(
												translationService.gettext(
													'Error deleting Ballot Box.',
												),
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

	$scope.removeVotingCardSet = function (vcs) {
		if (vcs && vcs.resourceId) {
			_.remove($scope.data.boundVotingCardSets, {
				resourceId: vcs.resourceId,
			});
			checkVotingCardSetsListButton();
			$scope.aform.$setDirty();
		}
	};

	$scope.list = {
		title: gettext('Ballot Boxes'),
		href: breadcrumb.parentLink('ballot-box-list'),
	};

	function votingCardSetListController($scope, modal) {
		$scope.entity = {
			parentTitle: gettext('Ballot Box'),
			bindingTitle: gettext('Voting Card Set'),
		};
		$scope.cancel = function () {
			modal.cancel();
		};
		$scope.add = function (boundVotingCardSets) {
			modal.hide(boundVotingCardSets);
		};
		$scope.listView = {
			resource: ballotBoxService.BallotBox.getVotingCardSets,
			filters: {
				ballotBoxId: $stateParams.ballotBox,
				excludedVotingCardSetIds: _.map(
					$scope.data.boundVotingCardSets,
					'resourceId',
				),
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

	$scope.votingCardSetAddFromTheList = function (ev) {
		modal
			.show({
				templateUrl: 'app/templates/bindingsDialog.html',
				scope: $scope,
				clickOutsideToClose: true,
				escapeToClose: true,
				preserveScope: true,
				targetEvent: ev,
				controller: votingCardSetListController,
			})
			.then(function (boundVotingCardSets) {
				if (boundVotingCardSets.length > 0) {
					$scope.aform.$setDirty();
					$scope.data.boundVotingCardSets = _.union(
						$scope.data.boundVotingCardSets,
						boundVotingCardSets,
					);
					checkVotingCardSetsListButton();
				}
			});
	};

	$scope.lock = function (event) {
		var idsToLock = [$scope.data.resourceId];

		if ($scope.aform.$dirty) {
			var confirm = modal.custom(
				gettext('Unsaved Changes'),
				gettext('Do you really want to save and lock this Ballot Box?'),
				gettext('Save and lock'),
				event,
			);
			modal.show(confirm).then(
				function () {
					getElectionEvent();
					updateBallotBox(idsToLock);
				},
				function () {
					// do nothing
				},
			);
		} else {
			getElectionEvent();
			updateBallotBox(idsToLock);
		}
	};

	$scope.mix = function (event) {
		var idsToMix = [$scope.data.resourceId];
		var warningMessage = translationService.getString(
			translationService.gettext('Do you really want to mix the ballot box?'),
		);
		var confirm = modal.confirm(
			translationService.gettext('Mix ballot box'),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				ballotBoxService.BallotBox.update(
					{
						electionEventId: $stateParams.electionEventId,
						key: 'mix_decrypt',
					},
					{
						idsToMixDecrypt: idsToMix,
						ignoreNotFound: true,
						ignoreNotReady: true,
					},
					function (data) {
						getBallotBox();
						var closedBallotBoxes =
							idsToMix.length -
							data.idsNotFound.length -
							data.idsNotReady.length;
						var closeMessage =
							closedBallotBoxes === 1
								? translationService.getString(
									translationService.gettext(
										'The ballot box was successfully mixed.',
									),
								)
								: translationService.getString(
									translationService.gettext(
										'There was an error mixing the ballot box.',
									),
								);
						toast.show(closeMessage);
					},
					function (response) {
						if (
							_.some(response.data.errors, {
								code: 'error.connecting.to.voting.portal',
							})
						) {
							toast.show(
								translationService.gettext(
									'Error connecting to the voting portal.',
								),
							);
							getBallotBox();

						}
					},
				);
			},
			function () {
				// do nothing
			},
		);
	};
};
