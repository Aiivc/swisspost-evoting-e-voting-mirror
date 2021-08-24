/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$state,
	$stateParams,
	$timeout,
	navigation,
	toast,
	modal,
	BallotBox,
	ballotBoxService,
	translationService,
	activeFilters,
	configElectionConstants,
) {
	'use strict';

	var _ = require('lodash');
	var t = translationService;

	// are we in selection mode?
	$scope.selectionMode = $stateParams.select;
	$scope.electionEventId = $stateParams.electionEventId;
	$scope.errors = {};

	// manage status & type filters
	$scope.filterItem = 'ballotBoxes';
	$scope.filterTabs = [
		configElectionConstants.STATUS_NEW,
		configElectionConstants.STATUS_LOCKED,
		configElectionConstants.STATUS_CLOSED,
	];
	$scope.filterItemType = 'ballotBoxesType';
	$scope.filterTypes = [
		configElectionConstants.TYPE_REGULAR,
		configElectionConstants.TYPE_TEST,
	];
	if (!activeFilters.getActiveFilter($scope.filterItem)) {
		activeFilters.setActiveFilter($scope.filterItem, $scope.filterTabs[0]);
	}
	if (!activeFilters.getActiveFilter($scope.filterItemType)) {
		activeFilters.setActiveFilter($scope.filterItemType, $scope.filterTypes[0]);
	}
	$scope.filterActive = activeFilters.getActiveFilter($scope.filterItem);
	$scope.filterActiveType = activeFilters.getActiveFilter(
		$scope.filterItemType,
	);
	$scope.onTabSelected = function (filter) {
		$scope.filterActive = filter;
		activeFilters.setActiveFilter($scope.filterItem, filter);
		$scope.listView.filters.status = activeFilters.getActiveFilter(
			$scope.filterItem,
		);
		$scope.listView.filters.type = activeFilters.getActiveFilter(
			$scope.filterItemType,
		);
		$scope.listView.initialize($scope.listView.filters);
	};
	$scope.onTypeSelected = function (filter) {
		$scope.filterActiveType = filter;
		activeFilters.setActiveFilter($scope.filterItemType, filter);
		$scope.listView.filters.status = activeFilters.getActiveFilter(
			$scope.filterItem,
		);
		$scope.listView.filters.type = activeFilters.getActiveFilter(
			$scope.filterItemType,
		);
		$scope.listView.initialize($scope.listView.filters);
	};

	$scope.listView = {
		resource: BallotBox.get,
		filters: {
			electionEventId: $stateParams.electionEventId,
			status: $scope.filterActive,
			type: $scope.filterActiveType,
		},
		columns: [
			{
				name: 'title',
				header: t.gettext('Title'),
				template:
					'<a ui-sref="ballot-box-edit({ electionEventId: item.electionEventId, ballotBox: item.resourceId })">{{item.title}}</a>',
			},
			{
				name: 'alias',
				header: t.gettext('Alias'),
			},
			{
				name: 'status',
				header: t.gettext('Next step'),
				template:
					'<span>' +
					`<span ng-if="item.status===\'New\'" translate>${configElectionConstants.NEXTSTEP_NEW}</span>` +
					`<span ng-if="item.status===\'Locked\'" translate>${configElectionConstants.NEXTSTEP_LOCKED}</span>` +
					`<span ng-if="item.status===\'Closed\'" translate>${configElectionConstants.NEXTSTEP_CLOSED}</span>` +
					`<span ng-if="item.status===\'Mixed\'" translate>${configElectionConstants.NEXTSTEP_MIXED}</span>` +
					'</span>',
			},
			{
				name: 'modificationDate',
				header: t.gettext('Details'),
				template:
					'<span><translate>Saved at</translate> {{item.modificationDate}}</span>',
			},
		],
	};

	$scope.delete = function (event) {
		var idsToRemove = _.map($scope.listView.selectedItems, 'resourceId');

		BallotBox.hasBindings(
			{
				electionEventId: $stateParams.electionEventId,
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage = t.getString(
					translationService.gettext(
						'Do you really want to delete the {{ballotBoxesCount}} selected ballot box(es)?',
					),
					{ballotBoxesCount: idsToRemove.length},
				);
				if (data.hasBindings) {
					var bindingsWaring = t.getString(
						translationService.gettext(
							'Some of the chosen ballot boxes are connected to one or more entities.',
						),
					);
					warningMessage = bindingsWaring + ' ' + warningMessage;
				}
				var confirm = modal.confirm(
					translationService.gettext('Delete ballot box(es)'),
					warningMessage,
					event,
				);
				modal.show(confirm).then(
					function () {
						ballotBoxService
							.remove($stateParams.electionEventId, idsToRemove, true)
							.then(function (response) {
								var numberOfFailedLocks =
									response.data.numberOfLockedEntities +
									response.data.numberOfEntitiesWithLockedChildren;
								if (numberOfFailedLocks > 0) {
									_.remove($scope.listView.selectedItems, function (item) {
										return !_.includes(
											response.data.idsNotDeleted,
											item.resourceId,
										);
									});
									$timeout(function () {
										toast.simple(
											translationService.gettext(
												'Some ballot box(es) could not be deleted due to locks.',
											),
											translationService.gettext('OK'),
										);
									}, 0);
								} else {
									$scope.listView.selectedItems = [];
									toast.show(
										translationService.gettext('Ballot box(es) deleted'),
									);
								}
								$scope.listView.dt.data.reload();
							});
					},
					function () {
						// do nothing
					},
				);
			},
		);
	};

	$scope.lock = function (event) {
		var idsToLock = _.map($scope.listView.selectedItems, 'resourceId');
		var warningMessage = t.getString(
			translationService.gettext(
				'Do you really want to lock the {{ballotBoxesCount}} selected ballot box(es)?',
			),
			{ballotBoxesCount: idsToLock.length},
		);
		var confirm = modal.confirm(
			translationService.gettext('Lock ballot box(es)'),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				BallotBox.update(
					{
						electionEventId: $stateParams.electionEventId,
						key: 'lock',
					},
					{
						idsToLock: idsToLock,
						ignoreDeleted: true,
						ignoreNotBoundToLockedEntities: true,
					},
					function (data) {
						var ballotBoxLockedDiff =
							idsToLock.length -
							data.numberOfEntitiesNotFound -
							data.numberOfEntitiesNotReady;
						var lockMessage =
							ballotBoxLockedDiff > 0
								? t.getString(
								translationService.gettext(
									'{{locked}} out of {{total}} ballot box(es) locked.',
								),
								{locked: ballotBoxLockedDiff, total: idsToLock.length},
								)
								: t.getString(
								translationService.gettext('No ballot boxes were locked.'),
								);
						if (data.numberOfEntitiesNotReady > 0) {
							_.remove($scope.listView.selectedItems, function (item) {
								return !_.includes(data.idsNotReady, item.resourceId);
							});
							lockMessage +=
								' ' +
								t.getString(
									translationService.gettext(
										'Please make sure that you have locked the related ballot(s) and electoral authoriti(es).',
									),
								);
							toast.simple(lockMessage, translationService.gettext('OK'));
						} else {
							toast.show(lockMessage);
							$scope.listView.selectedItems = [];
						}
						$scope.listView.dt.data.reload();
					},
				);
			},
			function () {
				// do nothing
			},
		);
	};

	$scope.mix = function (event) {
		var idsToMix = _.map($scope.listView.selectedItems, 'resourceId');
		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to mix the selected ballot boxes?',
			),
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
						var mixedBallotBoxes =
							idsToMix.length -
							data.idsNotFound.length -
							data.idsNotReady.length;
						var message =
							mixedBallotBoxes === idsToMix.length
								? translationService.getString(
								translationService.gettext(
									'Ballot boxes mixing operation started.',
								),
								)
								: translationService.getString(
								translationService.gettext(
									'There was an error mixing the ballot boxes.',
								),
								);
						toast.show(message);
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

						}
					},
				);
			},
			function () {
				// do nothing
			},
		);
	};

	$scope.back = function () {
		navigation.goBack('election-event-dashboard', {
			electionEventId: $stateParams.electionEventId,
		});
	};
};
