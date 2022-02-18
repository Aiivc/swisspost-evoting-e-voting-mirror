/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$rootScope,
	$state,
	$stateParams,
	toast,
	modal,
	navigation,
	breadcrumb,
	electionEventService,
	gettext,
	Upload,
) {
	'use strict';

	var moment = require('moment');
	var _ = require('lodash');

	var electionEventErrors = {
		default: gettext('There was an error saving the election event.'),
		'default.update': gettext(
			'There was an error updating the election event.',
		),
		'election.electionEventId.title.null': gettext(
			'The title cannot be empty.',
		),
		'election.electionEventId.title.empty': gettext(
			'The title cannot be empty.',
		),
		'election.electionEventId.title.tooLong': gettext('The title is too long.'),
		'election.electionEventId.gracePeriod.null': gettext(
			'The grace period cannot be empty.',
		),
		'election.electionEventId.gracePeriod.empty': gettext(
			'The grace period cannot be empty.',
		),
		'election.electionEventId.gracePeriod.tooLong': gettext(
			'The grace period is too long.',
		),
		'election.electionEventId.alias.tooLong': gettext('The alias is too long.'),
		'election.electionEventId.description.tooLong': gettext(
			'The description is too long.',
		),
		'election.electionEventId.dateFrom.invalidFormat': gettext(
			'The Start Date/Time is invalid.',
		),
		'election.electionEventId.dateTo.invalidFormat': gettext(
			'The End Date/Time is invalid.',
		),
		'election.electionEventId.dateTo.beforeDateFrom': gettext(
			'The End Date should not be before the Start Date.',
		),
		'electionEvent.cannot.update.locked': gettext(
			'Election event is already locked',
		),
		'electionEvent.cannot.delete.locked': gettext(
			'Cannot delete election event because it is locked.',
		),
		'entity.not.found': gettext('Election event not found.'),
	};

	var getError = function (input) {
		return electionEventErrors[input] ? electionEventErrors[input] : null;
	};

	var handleErrors = function (errors, defaultMessage) {
		if (errors[0].code === 'entity.not.found') {
			$scope.aform.$setPristine();
			toast.simple(gettext('Election event no longer exists.'), gettext('OK'));
			$state.go('election-event-list');
		} else if (electionEventErrors[errors[0].code]) {
			toast.show(electionEventErrors[errors[0].code]);
			if (errors[0].code === 'electionEvent.cannot.update.locked') {
				getElectionEvent();
			}
		} else {
			toast.simple(defaultMessage);
		}
	};

	var lockElectionEvent = function (idsToLock) {
		electionEventService.electionEventResource.update(
			{
				fieldName: 'lock',
			},
			{
				idsToLock: idsToLock,
			},
			function () {
				getElectionEvent();
				toast.show(gettext('Election Event locked.'));
			},
			function (err) {
				if (err.data.errors) {
					if (err.data.numberOfEntitiesNotFound > 0) {
						navigation.goBack('election-event-list', {
							electionEventId: $stateParams.electionEventId,
						});
						toast.simple(
							gettext('Election Event no longer exists.'),
							gettext('OK'),
						);
					} else if (err.data.errors.length > 0) {
						if (
							_.find(
								err.data.errors,
								'code',
								'cannot.lock.electionEvent.without.locked.bound.administrationAuthority',
							)
						) {
							toast.show(
								gettext(
									'Unable to lock election event without a locked administration board.',
								),
							);
						}
					} else {
						toast.show(gettext('Error locking Election Event.'));
					}
				}
			},
		);
	};

	var updateElectionEvent = function (lock) {
		var updateEvent = {
			electionEventId: $scope.data.resourceId,
			title: $scope.data.title,
			alias: $scope.data.alias,
			description: $scope.data.description,
			dateFrom: $scope.data.dateFrom + ' ' + $scope.data.timeFrom,
			dateTo: $scope.data.dateTo + ' ' + $scope.data.timeTo,
			timeZone: $scope.data.timeZone,
			boundAdministrationAuthorityId: $scope.adminAuthorityAC
				.selectedAdminAuthority
				? $scope.adminAuthorityAC.selectedAdminAuthority.value
				: null,
			gracePeriod: $scope.data.gracePeriod,
		};

		electionEventService.electionEventResource.update(
			{
				fieldName: 'id',
				id: $stateParams.electionEventId,
			},
			updateEvent,
			function (data) {
				$scope.isLoading = false;
				if (lock) {
					lockElectionEvent(lock);
				} else {
					if (data.entities) {
						$scope.data = data.entities[0];
						//re-render a few fields to remove whitspaces
						$scope.aform.title.$render();
						$scope.aform.alias.$render();
						$scope.aform.description.$render();
						$scope.aform.dateFrom.$render();
						$scope.aform.dateTo.$render();
						$scope.aform.timeFrom.$render();
						$scope.aform.timeTo.$render();
						$scope.aform.gracePeriod.$render();
					}
					getAllAdminAuthorities();
					toast.show(gettext('Election Event updated successfully.'));
				}
				$scope.aform.$setPristine();
				electionEventService.setElectionEventTitle($scope.data.title);
			},
			function (err) {
				$scope.isLoading = false;
				if (err.data.errors) {
					handleErrors(
						err.data.errors,
						getError('default.update') +
						(htmlTagsError(err.data.errors) >= 0
							? ' ' + gettext('No HTML tags allowed.')
							: ''),
					);
				}
			},
		);
	};

	$scope.creating = $state.current.name === 'election-event-new';
	$scope.isLoading = false;
	$scope.newElectionEventPlaceholder = gettext('New election event');
	$scope.timeZones = {};
	$scope.data = {
		title: '',
		alias: '',
		description: '',
		dateFrom: '',
		gracePeriod: '0',
		timeFrom: '',
		dateTo: '',
		timeTo: '',
		timeZone: null,
	};
	$scope.adminAuthorityAC = {
		noCache: true,
		isDisabled: false,
		selectedAdminAuthority: null,
		autoSelect: true,
		selectOnMatch: true,
		searchText: null,
	};

	function htmlTagsError(errorsArray) {
		return _.findIndex(errorsArray, function (item) {
			return _.includes(item.code, 'htmlTags');
		});
	}

	function getAllAdminAuthorities() {
		electionEventService.AdminAuthorityResource.get(
			{
				size: 9999,
			},
			function (data) {
				if (data.entities) {
					$scope.data.allAdminAuthorities = data.entities.map(function (x) {
						return {
							value: x.resourceId,
							display: x.title,
						};
					});
				} else {
					$scope.adminAuthorityAC.isDisabled = true;
				}
			},
			function () {
				$scope.adminAuthorityAC.isDisabled = true;
			},
		);
	}

	$scope.searchAdminAuthority = function (query) {
		var results = query
			? $scope.data.allAdminAuthorities.filter(createFilterFor(query))
			: $scope.data.allAdminAuthorities;
		return results;
	};

	function createFilterFor(query) {
		var lowercaseQuery = angular.lowercase(query);

		return function (item) {
			return angular.lowercase(item.display).indexOf(lowercaseQuery) >= 0;
		};
	}

	function getElectionEvent() {
		electionEventService.electionEventResource.get(
			{
				fieldName: 'id',
				id: $stateParams.electionEventId,
			},
			function (data) {
				if (data.entities) {
					$scope.data = data.entities[0];
					getAllAdminAuthorities();
					if ($scope.data.boundAdministrationAuthority) {
						$scope.adminAuthorityAC.selectedAdminAuthority = {
							display: $scope.data.boundAdministrationAuthority.title,
							value: $scope.data.boundAdministrationAuthority.resourceId,
						};
					}
					navigation.saveStateData({
						electionEventId: data.entities[0].resourceId,
					});
				}
			},
		);
	}

	if (!$scope.creating) {
		getElectionEvent();
	}

	$scope.setEncryptionParametersFile = function (
		encryptionParametersJWTFile,
		errFiles,
	) {
		if (errFiles.length == 0) {
			$scope.data.encryptionParametersJWTFile = encryptionParametersJWTFile;
		}
	};

	$scope.setRepresentationsFile = function (representationsFile, errFiles) {
		if (errFiles.length == 0) {
			$scope.data.representationsFile = representationsFile;
		}
	};

	$scope.setRepresentationsFileSignature = function (
		representationsFileSignature,
		errFiles,
	) {
		if (errFiles.length == 0) {
			$scope.data.representationsFileSignature = representationsFileSignature;
		}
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

		$scope.aform.timezone.$setDirty();

		if ($scope.data.dateTo && $scope.data.dateFrom) {
			$scope.aform.dateTo.$setValidity(
				'date',
				moment(dateTo).isAfter(dateFrom) && !moment(dateTo).isSame(dateFrom),
			);
		}

		if ($scope.aform.$valid) {
			$scope.isLoading = true;

			if ($scope.creating) {
				var newEvent = new electionEventService.electionEventResource();

				newEvent.title = $scope.data.title;
				newEvent.alias = $scope.data.alias;
				newEvent.description = $scope.data.description;
				newEvent.dateFrom = $scope.data.dateFrom + ' ' + $scope.data.timeFrom;
				newEvent.dateTo = $scope.data.dateTo + ' ' + $scope.data.timeTo;
				newEvent.timeZone = $scope.data.timeZone;
				newEvent.gracePeriod = $scope.data.gracePeriod;

				var upload = Upload.upload({
					url: '/ov-configuration/api/election_events',
					data: {
						newEvent: Upload.json(newEvent),
						encryptionParametersJWTFile:
						$scope.data.encryptionParametersJWTFile,
						representationFile: $scope.data.representationsFile,
						representationFileSignature:
						$scope.data.representationsFileSignature,
					},
				});
				upload.then(
					function (eventData) {
						$scope.isLoading = false;
						$scope.aform.$setPristine();
						if (eventData.data.id) {
							navigation.goTo(
								'election-event-edit',
								{
									electionEventId: eventData.data.id,
								},
								true,
							);
						} else {
							navigation.goBack('election-event-list');
						}
						toast.show(gettext('Election event saved.'));
					},
					function (err) {
						if (err.data.errors) {
							angular.forEach(err.data.errors, function (value) {
								if (htmlTagsError(err.data.errors) >= 0) {
									toast.show(gettext('No HTML tags allowed.'));
								} else {
									toast.show(
										getError(value.code)
											? getError(value.code)
											: getError('default'),
									);
								}
							});
						}
						$scope.isLoading = false;
					},
				);
			} else {
				updateElectionEvent();
			}
		} else {
			$scope.isLoading = false;
			$rootScope.$broadcast('errorFound');
		}
	};

	$scope.delete = function (event) {
		var idsToRemove = [$scope.data.resourceId];
		electionEventService.electionEventResource.hasBindings(
			{
				electionEventId: $stateParams.electionEventId,
				idsToRemove: idsToRemove,
			},
			function (data) {
				if (data.hasBindings) {
					var alert = modal.alert(
						gettext('Unable to delete election event'),
						gettext(
							'This election event could not be deleted because other entities are linked to it.',
						),
						event,
					);
					modal.show(alert);
				} else {
					var confirm = modal.confirm(
						gettext('Delete election event'),
						gettext('Do you really want to delete this election event?'),
						event,
					);
					modal.show(confirm).then(
						function () {
							var idsToRemove = [$scope.data.resourceId];
							electionEventService.remove(idsToRemove).then(
								function () {
									$scope.aform.$setPristine();
									toast.show(gettext('Election event deleted'));
									$state.go('election-event-list');
								},
								function (err) {
									if (err.data.errors) {
										toast.show(gettext('Error deleting election event.'));
									}
								},
							);
						},
						function () {
							// do nothing
						},
					);
				}
			},
		);
	};

	$scope.lock = function (event) {
		var idsToLock = [$scope.data.resourceId];

		if ($scope.aform.$dirty) {
			var confirm = modal.custom(
				gettext('Unsaved Changes'),
				gettext('Do you really want to save and lock this election event?'),
				gettext('Save and lock'),
				event,
			);
			modal.show(confirm).then(
				function () {
					updateElectionEvent(idsToLock);
				},
				function () {
					// do nothing
				},
			);
		} else {
			updateElectionEvent(idsToLock);
		}
	};

	$scope.list = {
		title: gettext('Election Events'),
		href: breadcrumb.parentLink('election-event-list'),
	};
};
