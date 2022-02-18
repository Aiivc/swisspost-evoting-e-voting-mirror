/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$state,
	$stateParams,
	$timeout,
	helpers,
	modal,
	translationService,
	entityType,
	electionEventService,
	entityLockService,
	Resources,
	contestConstants,
) {
	'use strict';

	$scope.errors = {};
	$scope.electionEventId = $stateParams.electionEventId;
	$scope.intialPageText = {
		set: translationService.gettext('Set as initial page'),
		unsure: translationService.gettext('Unset as initial page'),
	};
	$scope.fabMenu = {
		isOpen: false,
		tooltipVisible: false,
	};
	$scope.data = {
		isInitialPage: false,
		id: $stateParams.electionEventId,
		electionEvents: [],
	};

	var getCounters = function () {
		Resources.ElectionEvent.getCounters(
			{
				id: $stateParams.electionEventId,
			},
			function (data) {
				helpers.navigation.saveStateData({
					electionEventId: data.id,
				});
				$scope.data.id = data.id;
				$scope.data.title = data.title;
				$scope.data.counters = data.counters;

				// update service to update the menu
				electionEventService.electionEvent.counters = data.counters;
			},
		);
	};

	getCounters();

	Resources.ElectionEvent.get(
		{
			offset: 0,
			size: 1000,
		},
		function (data) {
			if (data.entities) {
				$scope.data.electionEvents = data.entities;
			}
		},
	);

	$scope.changeElectionEvent = function (id) {
		$state.go('election-event-dashboard', {
			electionEventId: id,
		});
	};

	$scope.contestFabMenuItems = [
		{
			name: translationService.gettext('Options'),
			link: contestConstants.OPTIONS,
			id: contestConstants.OPTIONS,
			icon: 'assets/icons/list.svg',
			tooltipDirection: 'right',
		},
		{
			name: translationService.gettext('List and Candidates'),
			link: contestConstants.LC,
			id: contestConstants.LC,
			icon: 'assets/icons/list.svg',
			tooltipDirection: 'right',
		},
	];

	$scope.$watch('fabMenu.isOpen', function (isOpen) {
		if (isOpen) {
			$timeout(function () {
				$scope.fabMenu.tooltipVisible = $scope.fabMenu.isOpen;
			}, 400);
		} else {
			$scope.fabMenu.tooltipVisible = $scope.fabMenu.isOpen;
		}
	});

	var confirmDeletion = function (warningMessage, entity, entityStrings, event) {
		var confirm = modal.confirm(
			translationService.getString(
				translationService.gettext('Delete all {{entityPlural}}'),
				{
					entityPlural: entityStrings.plural,
				},
			),
			warningMessage,
			event,
		);

		modal.show(confirm).then(
			function () {
				Resources[entity].delete(
					{
						electionEventId: $stateParams.electionEventId,
						key: 'all',
					},
					function (data) {
						if (data.totalEntities > 0) {
							var countFailedDeletions =
								data.numberOfLockedEntities +
								data.numberOfEntitiesWithLockedChildren;
							if (countFailedDeletions > 0) {
								helpers.toast.simple(
									translationService.getString(
										translationService.gettext(
											'{{count}} out of {{total}} {{entityType}} could not be deleted due to locks.',
										),
										{
											count: countFailedDeletions,
											total: data.totalEntities,
											entityType: entityStrings.unknown,
										},
									),
									translationService.gettext('OK'),
								);
							} else {
								helpers.toast.show(
									translationService.getString(
										translationService.gettext(
											'All {{entityPlural}} were deleted.',
										),
										{
											entityPlural: entityStrings.plural,
										},
									),
								);
							}
						} else {
							helpers.toast.show(
								translationService.getString(
									translationService.gettext(
										'There are no {{entityPlural}} to delete.',
									),
									{
										entityPlural: entityStrings.plural,
									},
								),
							);
						}
						getCounters();
					},
				);
			},
			function () {
				// do nothing
			},
		);
	};

	$scope.openMenu = function ($mdOpenMenu, ev) {
		$mdOpenMenu(ev);
	};

	$scope.deleteAll = function (entity, event) {
		var entityStrings = entityType.getEntityType(entity);
		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to delete all {{entityPlural}}?',
			),
			{
				entityPlural: entityStrings.plural,
			},
		);

		if (Resources[entity].hasBindings) {
			Resources[entity].hasBindings(
				{
					electionEventId: $stateParams.electionEventId,
					all: 'all',
				},
				function (data) {
					if (data.hasBindings) {
						var bindingsWaring = translationService.getString(
							translationService.gettext(
								'Some of the {{entityPlural}} are connected to one or more entities.',
							),
							{
								entityPlural: entityStrings.plural,
							},
						);
						warningMessage = [bindingsWaring, warningMessage].join(' ');
					}
					confirmDeletion(warningMessage, entity, entityStrings, event);
				},
			);
		} else {
			confirmDeletion(warningMessage, entity, entityStrings, event);
		}
	};

	$scope.lockAll = function (entity, event) {
		if (undefined !== Resources[entity].getAll) {
			var entityStrings = entityType.getEntityType(entity);
			entityLockService.lockAll(
				entityStrings.single,
				entityStrings.plural,
				$stateParams.electionEventId,
				Resources[entity],
				event,
			);
		} else {
			legacyLockAll(entity, event);
		}
	};

	/**
	 * @Deprecated
	 */
	function legacyLockAll(entity, event) {
		var entityLockedDiff = 0;
		var entityStrings = entityType.getEntityType(entity);
		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to lock all {{entityPlural}}?',
			),
			{
				entityPlural: entityStrings.plural,
			},
		);
		var confirm = modal.confirm(
			translationService.getString(
				translationService.gettext('Lock all {{entityPlural}}'),
				{
					entityPlural: entityStrings.plural,
				},
			),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				Resources[entity].update(
					{
						electionEventId: $stateParams.electionEventId,
						key: 'lock',
						value: 'all',
					},
					null,
					function (data) {
						if (data.totalEntities > 0) {
							if (data.numberOfEntitiesNotReady > 0) {
								entityLockedDiff =
									data.totalEntities - data.numberOfEntitiesNotReady;
								var lockMessage =
									entityLockedDiff > 0
										? translationService.getString(
										translationService.gettext(
											'{{locked}} out of {{total}} {{entityType}} locked.',
										),
										{
											locked: entityLockedDiff,
											total: data.totalEntities,
											entityType: entityStrings.unknown,
										},
										)
										: translationService.getString(
										translationService.gettext(
											'No {{entityPlural}} were locked.',
										),
										{
											entityPlural: entityStrings.plural,
										},
										);
								var entityErrors = {
									Contest: translationService.getString(
										translationService.gettext(
											'Please make sure that you have defined questions or lists/candidates in the {{entityPlural}}.',
										),
										{
											entityPlural: entityStrings.plural,
										},
									),
									BallotBox: translationService.getString(
										translationService.gettext(
											'Please make sure that you have locked the related ballot(s) and electoral authoriti(es).',
										),
									),
									Ballot: translationService.getString(
										translationService.gettext(
											'Please make sure that you have added at least one contest and all related contests are locked.',
										),
									),
									VotingCardSet: translationService.getString(
										translationService.gettext(
											'Please make sure that you have locked the related ballotbox(es).',
										),
									),
								};
								lockMessage += entityErrors[entity]
									? ' ' + entityErrors[entity]
									: '';
								helpers.toast.simple(
									lockMessage,
									translationService.gettext('OK'),
								);
							} else {
								//check the numbers of entities really locked
								if (data.numberOfEntitiesLocked == 0) {
									helpers.toast.show(
										translationService.getString(
											translationService.gettext(
												'No {{ entityName }} were locked.',
											),
											{
												entityName: entityStrings.plural,
											},
										),
									);
								} else {
									helpers.toast.show(
										translationService.getString(
											translationService.gettext(
												'All {{entityPlural}} were locked.',
											),
											{
												entityPlural: entityStrings.plural,
											},
										),
									);
								}
							}
						} else {
							helpers.toast.show(
								translationService.getString(
									translationService.gettext(
										'There are no {{entityPlural}} to lock.',
									),
									{
										entityPlural: entityStrings.plural,
									},
								),
							);
						}

						getCounters();
					},
				);
			},
			function () {
				// do nothing
			},
		);
	}
};
