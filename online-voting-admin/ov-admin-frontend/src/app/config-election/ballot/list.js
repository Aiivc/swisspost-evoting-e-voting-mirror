/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$timeout,
	$stateParams,
	modal,
	navigation,
	toast,
	Ballot,
	ballotService,
	translationService,
	configElectionConstants,
) {
	'use strict';

	var _ = require('lodash');

	// are we in selection mode?
	$scope.selectionMode = $stateParams.select;
	$scope.electionEventId = $stateParams.electionEventId;

	$scope.listView = {
		resource: Ballot.get,
		filters: {
			electionEventId: $stateParams.electionEventId,
		},
		columns: [
			{
				name: 'title',
				header: translationService.gettext('Title'),
				template:
					'<a ui-sref="ballot-edit({ electionEventId: item.electionEventId, ballot: item.resourceId })">{{item.title}}</a>',
			},
			{
				name: 'alias',
				header: translationService.gettext('Alias'),
			},
			{
				name: 'status',
				header: translationService.gettext('Status'),
				template: '<span>{{item.status | translate}}</span>',
			},
			{
				name: 'modificationDate',
				header: translationService.gettext('Details'),
				template:
					'<span><translate>Saved at</translate> {{item.modificationDate}}</span>',
			},
		],
	};

	$scope.errors = {};

	$scope.back = function () {
		navigation.goBack('election-event-dashboard', {
			electionEventId: $stateParams.electionEventId,
		});
	};

	$scope.delete = function (event) {
		var idsToRemove = _.map($scope.listView.selectedItems, 'resourceId');

		Ballot.hasBindings(
			{
				electionEventId: $stateParams.electionEventId,
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage = translationService.getString(
					translationService.gettext(
						'Do you really want to delete the {{ballotsCount}} selected ballot(s)?',
					),
					{
						ballotsCount: idsToRemove.length,
					},
				);
				if (data.hasBindings) {
					var bindingsWaring = translationService.getString(
						translationService.gettext(
							'Some of the chosen ballots are connected to one or more entities.',
						),
					);
					warningMessage = bindingsWaring + ' ' + warningMessage;
				}
				var confirm = modal.confirm(
					translationService.gettext('Delete ballot(s)'),
					warningMessage,
					event,
				);
				modal.show(confirm).then(
					function () {
						ballotService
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
												'Some ballot(s) could not be deleted due to locks.',
											),
											translationService.gettext('OK'),
										);
									}, 0);
								} else {
									$scope.listView.selectedItems = [];
									toast.show(translationService.gettext('Ballot(s) deleted'));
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
		var ballotLockedDiff = 0;
		var idsToLock = _.map($scope.listView.selectedItems, 'resourceId');
		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to lock the {{ballotsCount}} selected ballot(s)?',
			),
			{
				ballotsCount: idsToLock.length,
			},
		);
		var confirm = modal.confirm(
			translationService.gettext('Lock ballot(s).'),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				Ballot.update(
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
						ballotLockedDiff =
							idsToLock.length -
							data.numberOfEntitiesNotFound -
							data.numberOfEntitiesNotReady;
						var lockMessage =
							ballotLockedDiff > 0
								? translationService.getString(
									translationService.gettext(
										'{{locked}} out of {{total}} ballot(s) locked.',
									),
									{
										locked: ballotLockedDiff,
										total: idsToLock.length,
									},
								)
								: translationService.getString(
									translationService.gettext('No ballots were locked.'),
								);
						if (data.numberOfEntitiesNotReady > 0) {
							_.remove($scope.listView.selectedItems, function (item) {
								return !_.includes(data.idsNotReady, item.resourceId);
							});
							lockMessage +=
								' ' +
								translationService.getString(
									translationService.gettext(
										'Please make sure that you have added at least one contest and all related contests are locked.',
									),
								);
							toast.simple(lockMessage, translationService.gettext('OK'));
						} else {
							$scope.listView.selectedItems = [];
							toast.show(lockMessage);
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

	$scope.back = function () {
		navigation.goBack('election-event-dashboard', {
			electionEventId: $stateParams.electionEventId,
		});
	};
};
