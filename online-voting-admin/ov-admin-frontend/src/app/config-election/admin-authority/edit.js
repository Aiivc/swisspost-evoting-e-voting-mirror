/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/*jshint multistr: true */

var _ = require('lodash');

module.exports = function (
	$scope,
	$rootScope,
	$stateParams,
	toast,
	modal,
	navigation,
	breadcrumb,
	adminAuthorityService,
	gettext,
) {
	'use strict';

	$scope.errors = {};
	$scope.creating =
		!$stateParams.adminAuthority || $stateParams.adminAuthority === 'new';
	$scope.isLoading = false;
	$scope.newAdminAuthorityPlaceholder = gettext('New administration board');
	$scope.electionEventAddFromListButtonEnabled = false;
	$scope.data = {};

	var adminAuthorityErrors = {
		'entity.not.found': gettext('Administration Board not found.'),
		'administrationAuthority.cannot.update.locked': gettext(
			'Administration Board is already locked',
		),
		'administrationAuthority.cannot.delete.locked': gettext(
			'Cannot delete administration board because it is locked.',
		),
		'administrationAuthority.cannot.delete.locked.electionEvent': gettext(
			'Cannot delete administration board because it is bound to locked election events.',
		),
	};

	function getAdminAuthority() {
		adminAuthorityService.AdminAuthorityResource.get(
			{
				key: 'id',
				value: $stateParams.adminAuthority,
			},
			function (data) {
				if (data.entities) {
					$scope.data = data.entities[0];
					if (!$scope.data.administrationBoardMembers) {
						$scope.data.administrationBoardMembers = [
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
					checkElectionEventListButton();
				}
			},
		);
	}

	function checkElectionEventListButton() {
		adminAuthorityService.AdminAuthorityResource.getElectionEvents(
			{
				adminAuthorityId: $stateParams.adminAuthority,
				excludedElectionEventIds: _.map(
					$scope.data.boundElectionEvents,
					'resourceId',
				),
			},
			function (data) {
				$scope.electionEventAddFromListButtonEnabled = data.entities.length > 0;
			},
		);
	}

	function lockAdministrationAuthority(idsToLock) {
		adminAuthorityService.AdminAuthorityResource.update(
			{
				key: 'lock',
			},
			{
				idsToLock: idsToLock,
			},
			function () {
				getAdminAuthority();
				toast.show(gettext('Administration board locked.'));
			},
			function (err) {
				if (err.data.errors) {
					if (err.data.numberOfEntitiesNotFound > 0) {
						navigation.goBack('admin-authority-list', {
							electionEventId: $stateParams.electionEventId,
						});
						toast.simple(
							gettext('Administration board no longer exists.'),
							gettext('OK'),
						);
					} else if (err.data.numberOfEntitiesNotReady > 0) {
						toast.simple(
							gettext(
								'Administration board not locked. Please make sure that you have added at least one locked election event.',
							),
							gettext('OK'),
						);
					} else {
						toast.show(gettext('Error locking administration board.'));
					}
				}
			},
		);
	}

	if (!$scope.creating) {
		getAdminAuthority();
	} else {
		$scope.data = {
			title: '',
			alias: '',
			description: '',
			minimumThreshold: 1,
			administrationBoardMembers: [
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
	}

	var saveNewAdminAuthority = function () {
		var newAdminAuthority = new adminAuthorityService.AdminAuthorityResource();

		newAdminAuthority.title = $scope.data.title;
		newAdminAuthority.alias = $scope.data.alias;
		newAdminAuthority.description = $scope.data.description;
		newAdminAuthority.minimumThreshold = $scope.data.minimumThreshold;
		newAdminAuthority.administrationBoardMembers =
			$scope.data.administrationBoardMembers;

		newAdminAuthority.$save().then(
			function (data) {
				$scope.aform.$setPristine();
				if (data.id) {
					navigation.goTo(
						'admin-authority-edit',
						{
							adminAuthority: data.id,
						},
						true,
					);
				} else {
					navigation.goBack('admin-authority-list');
				}
				$scope.aform.$setPristine();
				$scope.aform.$setUntouched();
				$scope.isLoading = false;
				toast.show(gettext('Administration Board saved.'));
			},
			function (err) {
				$scope.isLoading = false;
				if (err.data.errors) {
					$rootScope.$broadcast('errorFound');
					if (htmlTagsError(err.data.errors) >= 0) {
						toast.show(gettext('No HTML tags allowed.'));
					} else {
						toast.show(gettext('Error saving administration board.'));
					}
				}
			},
		);
	};

	var updateAdminAuthority = function (lock) {
		var updateAdminAuthority = {
			title: $scope.data.title,
			alias: $scope.data.alias,
			description: $scope.data.description,
			minimumThreshold: $scope.data.minimumThreshold,
			administrationBoardMembers: $scope.data.administrationBoardMembers,
			boundElectionEventIds: _.map(
				$scope.data.boundElectionEvents,
				'resourceId',
			),
		};

		adminAuthorityService.AdminAuthorityResource.update(
			{
				key: 'id',
				value: $stateParams.adminAuthority,
			},
			updateAdminAuthority,
			function (data) {
				$scope.isLoading = false;
				if (lock) {
					lockAdministrationAuthority(lock);
				} else {
					if (data.entities) {
						$scope.data = data.entities[0];
						$scope.aform.title.$render();
						$scope.aform.alias.$render();
						$scope.aform.description.$render();
						toast.show(gettext('Administration Board updated successfully.'));
						checkElectionEventListButton();
					}
				}
				$scope.aform.$setPristine();
				$scope.aform.$setUntouched();
			},
			function (errors) {
				$scope.isLoading = false;
				if (errors.data && errors.data.errors) {
					if (errors.data.errors[0].code === 'entity.not.found') {
						$scope.aform.$setPristine();
						toast.simple(
							gettext('Administration Board no longer exists.'),
							gettext('OK'),
						);
						navigation.goBack('admin-authority-list', {
							electionEventId: $stateParams.electionEventId,
						});
					} else {
						if (errors.data.errors) {
							angular.forEach(errors.data.errors, function (value) {
								if (value.code === 'entity.not.found') {
									$scope.aform.$setPristine();
									toast.simple(
										gettext('Administration board no longer exists.'),
										gettext('OK'),
									);
									navigation.goBack('admin-authority-list', {
										electionEventId: $stateParams.electionEventId,
									});
								} else if (adminAuthorityErrors[errors.data.errors[0].code]) {
									toast.show(adminAuthorityErrors[errors.data.errors[0].code]);
									getAdminAuthority();
								} else {
									if (htmlTagsError(errors.data.errors) >= 0) {
										toast.show(gettext('No HTML tags allowed.'));
									} else {
										toast.show(gettext('Error saving administration board.'));
									}
									$scope.$broadcast('errorFound');
								}
							});
						}
					}
				}
			},
		);
	};

	function htmlTagsError(errorsArray) {
		return _.findIndex(errorsArray, function (item) {
			return _.includes(item.code, 'htmlTags');
		});
	}

	$scope.save = function () {
		$scope.errors = {};

		_.forEach($scope.data.administrationBoardMembers, function (q, mkey) {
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
				saveNewAdminAuthority();
			} else {
				updateAdminAuthority();
			}
		} else {
			$scope.isLoading = false;
			$rootScope.$broadcast('errorFound');
		}
	};

	$scope.removeElectionEvent = function (electionEvent) {
		if (electionEvent && electionEvent.resourceId) {
			_.remove($scope.data.boundElectionEvents, {
				resourceId: electionEvent.resourceId,
			});
			checkElectionEventListButton();
			$scope.aform.$setDirty();
		}
	};

	$scope.list = {
		title: gettext('Administration Boards'),
		href: breadcrumb.parentLink('admin-authority-list'),
	};

	function adminAuthorityListController($scope, modal) {
		$scope.entity = {
			parentTitle: gettext('Administration Board'),
			bindingTitle: gettext('Election Event'),
		};
		$scope.cancel = function () {
			modal.cancel();
		};
		$scope.add = function (boundElectionEvents) {
			modal.hide(boundElectionEvents);
		};
		$scope.listView = {
			resource: adminAuthorityService.AdminAuthorityResource.getElectionEvents,
			filters: {
				adminAuthorityId: $stateParams.adminAuthority,
				excludedElectionEventIds: _.map(
					$scope.data.boundElectionEvents,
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

	$scope.electionEventAddFromTheList = function (ev) {
		modal
			.show({
				templateUrl: 'app/templates/bindingsDialog.html',
				scope: $scope,
				clickOutsideToClose: true,
				escapeToClose: true,
				preserveScope: true,
				targetEvent: ev,
				controller: adminAuthorityListController,
			})
			.then(function (boundElectionEvents) {
				if (boundElectionEvents.length > 0) {
					$scope.aform.$setDirty();
					$scope.data.boundElectionEvents = _.union(
						$scope.data.boundElectionEvents,
						boundElectionEvents,
					);
					checkElectionEventListButton();
				}
			});
	};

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

	$scope.delete = function (event) {
		var idsToRemove = [$scope.data.resourceId];
		adminAuthorityService.AdminAuthorityResource.hasBindings(
			{
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage = gettext(
					'Do you really want to delete this administration board?',
				);
				if (data.hasBindings) {
					var bindingsWaring = gettext(
						'This administration board is connected to one or more entities.',
					);
					warningMessage = gettext('Do you really want to delete it?');
					warningMessage = [bindingsWaring, warningMessage].join(' ');
				}
				var confirm = modal.confirm(
					gettext('Delete administration board'),
					warningMessage,
					event,
				);
				modal.show(confirm).then(
					function () {
						var idsToRemove = [$scope.data.resourceId];
						adminAuthorityService.remove(idsToRemove).then(
							function () {
								$scope.aform.$setPristine();
								toast.show(gettext('Administration board deleted'));
								navigation.goBack('admin-authority-list', {
									electionEventId: $stateParams.electionEventId,
								});
							},
							function (err) {
								if (err.data.errors) {
									if (adminAuthorityErrors[err.data.errors[0].code]) {
										toast.show(adminAuthorityErrors[err.data.errors[0].code]);
										getAdminAuthority();
									} else {
										toast.show(gettext('Error deleting administration board.'));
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

		_.forEach($scope.data.administrationBoardMembers, function (q, mkey) {
			if (
				$scope.aform.membersList['member' + (mkey + 1)] &&
				$scope.aform.membersList['member' + (mkey + 1)].$invalid
			) {
				$scope.aform.membersList['member' + (mkey + 1)].$setDirty();
				$scope.aform.membersList['member' + (mkey + 1)].$setTouched();
			}
		});

		if ($scope.aform.$invalid) {
			$rootScope.$broadcast('errorFound');
		} else if ($scope.aform.$dirty) {
			var confirm = modal.custom(
				gettext('Unsaved Changes'),
				gettext(
					'Do you really want to save and lock this administration board?',
				),
				gettext('Save and lock'),
				event,
			);
			modal.show(confirm).then(
				function () {
					updateAdminAuthority(idsToLock);
				},
				function () {
					// do nothing
				},
			);
		} else {
			updateAdminAuthority(idsToLock);
		}
	};

	$scope.$watch('data.minimumThreshold', function (newValue, oldValue) {
		if (!newValue) {
			$scope.data.minimumThreshold = oldValue ? oldValue : 1;
		}
	});

	$scope.$watch(
		'data.administrationBoardMembers',
		function (newValue) {
			if (newValue && newValue.length < $scope.data.minimumThreshold) {
				$scope.data.minimumThreshold = newValue.length;
			}
		},
		true,
	);
};
