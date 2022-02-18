/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
var _ = require('lodash');

module.exports = function (
	$rootScope,
	$scope,
	$stateParams,
	toast,
	modal,
	navigation,
	breadcrumb,
	Resources,
	electoralAuthorityService,
	gettext,
) {
	'use strict';

	$scope.errors = {};
	$scope.creating =
		!$stateParams.electoralAuthority ||
		$stateParams.electoralAuthority === 'new';
	$scope.electionEventId = {};
	$scope.isLoading = false;
	$scope.newElectoralAuthorityPlaceholder = gettext('New electoral authority');
	$scope.ballotBoxAddFromListButtonEnabled = false;
	$scope.data = {};

	var electoralAuthorityErrors = {
		'electoralAuthority.cannot.update.locked': gettext(
			'Electoral Authority is already locked',
		),
		'electoralAuthority.cannot.delete.locked': gettext(
			'Cannot delete electoral authority because it is locked.',
		),
		'electoralAuthority.cannot.delete.locked.ballotBoxes': gettext(
			'Cannot delete electoral authority because it is bound to locked ballot boxes.',
		),
	};

	function htmlTagsError(errorsArray) {
		return _.findIndex(errorsArray, function (item) {
			return _.includes(item.code, 'htmlTags');
		});
	}

	var getElectionEvent = function () {
		Resources.ElectionEvent.get(
			{
				fieldName: 'id',
				id: $stateParams.electionEventId,
			},
			function (data) {
				if (data.entities) {
					$scope.electionEventId = data.entities[0];
				}
			},
		);
	};

	var checkBallotBoxesListButton = function () {
		Resources.ElectoralAuthority.getBallotBoxes(
			{
				electoralAuthorityId: $stateParams.electoralAuthority,
				excludedBallotBoxIds: _.map($scope.data.boundBallotBoxes, 'resourceId'),
			},
			function (data) {
				$scope.ballotBoxAddFromListButtonEnabled = data.entities.length > 0;
			},
		);
	};

	var getElectoralAuthority = function () {
		Resources.ElectoralAuthority.get(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'id',
				value: $stateParams.electoralAuthority,
			},
			function (data) {
				if (data.entities) {
					$scope.data = data.entities[0];
					$scope.data.minimumThreshold = $scope.data.minimumThreshold
						? $scope.data.minimumThreshold
						: 1;
					if (!$scope.data.electoralBoardMembers) {
						$scope.data.electoralBoardMembers = [
							{
								order: 0,
								memberName: '',
							},
							{
								order: 1,
								memberName: '',
							},
						];
					}
					getElectionEvent($scope.creating);
					navigation.saveStateData({
						electionEventId: data.entities[0].resourceId,
					});
					checkBallotBoxesListButton();
					$scope.aform.$setPristine();
				}
			},
		);
	};

	var handleErrors = function (errors, defaultMessage) {
		if (errors[0].code === 'entity.not.found') {
			$scope.aform.$setPristine();
			toast.simple(
				gettext('Electoral authority no longer exists.'),
				gettext('OK'),
			);
			navigation.goBack('electoral-authority-list', {
				electionEventId: $stateParams.electionEventId,
			});
		}
		if (electoralAuthorityErrors[errors[0].code]) {
			toast.show(electoralAuthorityErrors[errors[0].code]);
			getElectoralAuthority();
		} else {
			toast.show(defaultMessage);
		}
	};

	var lockElectoralAuthority = function (idsToLock) {
		Resources.ElectoralAuthority.update(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'lock',
			},
			{
				idsToLock: idsToLock,
			},
			function () {
				getElectoralAuthority();
				toast.show(gettext('Electoral Authority locked.'));
			},
			function (err) {
				if (err.data.errors) {
					if (err.data.numberOfEntitiesNotFound > 0) {
						navigation.goBack('electoral-authority-list', {
							electionEventId: $stateParams.electionEventId,
						});
						toast.simple(
							gettext('Electoral Authority no longer exists.'),
							gettext('OK'),
						);
					} else {
						toast.show(gettext('Error locking Electoral Authority'));
					}
				}
			},
		);
	};

	if (!$scope.creating) {
		getElectoralAuthority();
	} else {
		$scope.data = {
			title: '',
			alias: '',
			description: '',
			minimumThreshold: 1,
			electoralBoardMembers: [
				{
					order: 0,
					memberName: '',
				},
				{
					order: 1,
					memberName: '',
				},
			],
		};
		getElectionEvent($scope.creating);
	}

	var renumberMembers = function (collection) {
		var order = 0,
			increment = 1;

		collection = _.sortBy(collection, function (obj) {
			return parseInt(obj.order);
		});
		_.each(collection, function (x) {
			x.order = order;
			order += increment;
		});
	};

	$scope.removeMember = function (item, collection) {
		if (item) {
			_.remove(collection, item);
			renumberMembers(collection);
			if ($scope.aform.$pristine) {
				$scope.aform.$setDirty();
			}
		}
	};

	$scope.addMember = function (collection) {
		if ($scope.aform.membersList.$invalid) {
			_.forEach($scope.aform.membersList.$error.required, function (field) {
				field.$setDirty();
			});
			$rootScope.$broadcast('errorFound');
		} else {
			var m = {
				order: 999999,
				memberName: '',
			};
			collection.push(m);
			renumberMembers(collection);
			if ($scope.aform.$pristine) {
				$scope.aform.$setDirty();
			}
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

	var updateElectoralAuthority = function (lock) {
		var updateElectoralAuthority = {
			title: $scope.data.title,
			alias: $scope.data.alias,
			description: $scope.data.description,
			minimumThreshold: $scope.data.minimumThreshold,
			electoralBoardMembers: $scope.data.electoralBoardMembers,
			boundBallotBoxIds: _.map($scope.data.boundBallotBoxes, 'resourceId'),
		};

		Resources.ElectoralAuthority.update(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'id',
				value: $stateParams.electoralAuthority,
			},
			updateElectoralAuthority,
			function (data) {
				$scope.isLoading = false;

				if (lock) {
					lockElectoralAuthority(lock);
				} else {
					if (data.entities) {
						$scope.data = data.entities[0];
						$scope.data.minimumThreshold = $scope.data.minimumThreshold
							? $scope.data.minimumThreshold
							: 1;
						if (!$scope.data.electoralBoardMembers) {
							$scope.data.electoralBoardMembers = [
								{
									order: 0,
									memberName: '',
								},
								{
									order: 1,
									memberName: '',
								},
							];
						}
						//re-render a few fields to remove whitspaces
						$scope.aform.title.$render();
						$scope.aform.alias.$render();
						$scope.aform.description.$render();
						toast.show(gettext('Electoral Authority updated successfully.'));
					}
				}
				checkBallotBoxesListButton();
				$scope.aform.$setPristine();
				$scope.aform.$setUntouched();
			},
			function (err) {
				$scope.isLoading = false;
				if (err.data.errors) {
					$rootScope.$broadcast('errorFound');
					handleErrors(
						err.data.errors,
						gettext(
							'Error saving electoral authority.' +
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
		$scope.errors = {};

		_.forEach($scope.data.electoralBoardMembers, function (q, mkey) {
			if (
				$scope.aform.membersList['member' + (mkey + 1)] &&
				$scope.aform.membersList['member' + (mkey + 1)].$invalid
			) {
				$scope.aform.membersList['member' + (mkey + 1)].$setDirty();
				$scope.aform.membersList['member' + (mkey + 1)].$setTouched();
			}
		});

		if ($scope.aform.$valid) {
			$scope.isLoading = true;

			if ($scope.creating) {
				var newElectoralAuthority = new Resources.ElectoralAuthority();

				newElectoralAuthority.title = $scope.data.title;
				newElectoralAuthority.alias = $scope.data.alias;
				newElectoralAuthority.description = $scope.data.description;
				newElectoralAuthority.minimumThreshold = $scope.data.minimumThreshold;
				newElectoralAuthority.electoralBoardMembers =
					$scope.data.electoralBoardMembers;

				newElectoralAuthority
					.$save({
						electionEventId: $stateParams.electionEventId,
					})
					.then(
						function (data) {
							$scope.aform.$setPristine();
							if (data.id) {
								navigation.goTo(
									'electoral-authority-edit',
									{
										electionEventId: data.electionEventId,
										electoralAuthority: data.id,
									},
									true,
								);
							} else {
								navigation.goBack('electoral-authority-list');
							}
							$scope.aform.$setPristine();
							$scope.aform.$setUntouched();
							$scope.isLoading = false;
							toast.show(gettext('Electoral Authority saved.'));
						},
						function (err) {
							$scope.isLoading = false;
							if (err.data.errors) {
								getElectionEvent(false);
								$rootScope.$broadcast('errorFound');
								if (htmlTagsError(err.data.errors) >= 0) {
									toast.show(gettext('No HTML tags allowed.'));
								} else {
									toast.show(gettext('Error saving electoral authority.'));
								}
							}
						},
					);
			} else {
				getElectionEvent();
				updateElectoralAuthority();
			}
		} else {
			$scope.isLoading = false;
			$rootScope.$broadcast('errorFound');
		}
	};

	$scope.delete = function (event) {
		var idsToRemove = [$scope.data.resourceId];
		Resources.ElectoralAuthority.hasBindings(
			{
				electionEventId: $stateParams.electionEventId,
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage = gettext(
					'Do you really want to delete this electoral authority?',
				);
				if (data.hasBindings) {
					var bindingsWaring = gettext(
						'This electoral authority is connected to one or more entities.',
					);
					warningMessage = gettext('Do you really want to delete it?');
					warningMessage = [bindingsWaring, warningMessage].join(' ');
				}
				var confirm = modal.confirm(
					gettext('Delete electoral authority'),
					warningMessage,
					event,
				);
				modal.show(confirm).then(
					function () {
						var idsToRemove = [$scope.data.resourceId];
						electoralAuthorityService
							.remove($stateParams.electionEventId, idsToRemove)
							.then(
								function () {
									$scope.aform.$setPristine();
									toast.show(gettext('Electoral authority deleted'));
									navigation.goBack('electoral-authority-list', {
										electionEventId: $stateParams.electionEventId,
									});
								},
								function (err) {
									if (err.data.errors) {
										if (electoralAuthorityErrors[err.data.errors[0].code]) {
											toast.show(
												electoralAuthorityErrors[err.data.errors[0].code],
											);
											getElectoralAuthority();
										} else {
											toast.show(
												gettext('Error deleting electoral authority.'),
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

	$scope.list = {
		title: gettext('Electoral Authorities'),
		href: breadcrumb.parentLink('electoral-authority-list'),
	};

	function ballotBoxListController($scope, modal) {
		$scope.entity = {
			parentTitle: gettext('Electoral Authority'),
			bindingTitle: gettext('Ballot Box'),
		};
		$scope.cancel = function () {
			modal.cancel();
		};
		$scope.add = function (boundBallotBoxes) {
			modal.hide(boundBallotBoxes);
		};
		$scope.listView = {
			resource: Resources.ElectoralAuthority.getBallotBoxes,
			filters: {
				electoralAuthorityId: $stateParams.electoralAuthority,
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
					checkBallotBoxesListButton();
				}
			});
	};

	$scope.lock = function (event) {
		var idsToLock = [$scope.data.resourceId];
		var memberEmpty = false;

		_.forEach($scope.data.electoralBoardMembers, function (q, mkey) {
			if (
				$scope.aform.membersList['member' + (mkey + 1)] &&
				$scope.aform.membersList['member' + (mkey + 1)].$invalid
			) {
				$scope.aform.membersList['member' + (mkey + 1)].$setDirty();
				$scope.aform.membersList['member' + (mkey + 1)].$setTouched();
				memberEmpty = true;
			}
		});

		if (memberEmpty) {
			$rootScope.$broadcast('errorFound');
		} else if ($scope.aform.$dirty) {
			var confirm = modal.custom(
				gettext('Unsaved Changes'),
				gettext(
					'Do you really want to save and lock this electoral authority?',
				),
				gettext('Save and lock'),
				event,
			);
			modal.show(confirm).then(
				function () {
					updateElectoralAuthority(idsToLock);
				},
				function () {
					// do nothing
				},
			);
		} else {
			updateElectoralAuthority(idsToLock);
		}
	};

	$scope.$watch('data.minimumThreshold', function (newValue, oldValue) {
		if (!newValue) {
			$scope.data.minimumThreshold = oldValue ? oldValue : 1;
		}
	});

	$scope.$watch(
		'data.electoralBoardMembers',
		function (newValue) {
			if (newValue && newValue.length < $scope.data.minimumThreshold) {
				$scope.data.minimumThreshold = newValue.length;
			}
		},
		true,
	);
};
