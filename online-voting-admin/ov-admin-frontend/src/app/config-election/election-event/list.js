/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$stateParams,
	electionEventService,
	ElectionEvent,
	Datatable,
	modal,
	toast,
	translationService,
	configElectionConstants,
) {
	'use strict';

	var _ = require('lodash');

	$scope.listView = {
		resource: ElectionEvent.get,
		columns: [
			{
				name: 'title',
				header: translationService.gettext('Title'),
				template:
					'<a ui-sref="election-event-dashboard({ electionEventId: item.resourceId })">{{item.title}}</a>',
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

	$scope.delete = function (event) {
		var idsToRemove = _.map($scope.listView.selectedItems, 'resourceId');
		var confirm = modal.confirm(
			translationService.gettext('Delete election event(s)'),
			translationService.getString(
				translationService.gettext(
					'Do you really want to delete the {{electionEventsCount}} selected election event(s)?',
				),
				{
					electionEventsCount: idsToRemove.length,
				},
			),
			event,
		);
		modal.show(confirm).then(
			function () {
				electionEventService.remove(idsToRemove, true).then(function (response) {
					if (
						response.data.idsNotDeleted &&
						response.data.idsNotDeleted.length > 0
					) {
						var errorMessage;
						_.remove($scope.listView.selectedItems, function (item) {
							return !_.includes(response.data.idsNotDeleted, item.resourceId);
						});
						if (
							response.data.numberOfLockedEntities > 0 &&
							response.data.idsNotDeleted.length ===
							response.data.numberOfLockedEntities
						) {
							errorMessage = translationService.gettext(
								response.data.idsNotDeleted.length +
								' ' +
								'out of' +
								' ' +
								idsToRemove.length +
								' ' +
								'election event(s) could not be deleted due to locks.',
							);
						} else if (
							response.data.numberOfLockedEntities > 0 &&
							response.data.idsNotDeleted.length >
							response.data.numberOfLockedEntities
						) {
							errorMessage = translationService.gettext(
								response.data.idsNotDeleted.length +
								' ' +
								'out of' +
								' ' +
								idsToRemove.length +
								' ' +
								'election event(s) could not be deleted due to locks and dependencies.',
							);
						} else {
							errorMessage = translationService.gettext(
								response.data.idsNotDeleted.length +
								' ' +
								'out of' +
								' ' +
								idsToRemove.length +
								' ' +
								'election event(s) could not be deleted due to dependencies.',
							);
						}
						toast.simple(errorMessage, translationService.gettext('OK'));
					} else {
						$scope.listView.selectedItems = [];
						toast.show(translationService.gettext('Election event(s) deleted'));
					}
					$scope.listView.dt.data.reload();
				});
			},
			function () {
				// do nothing
			},
		);
	};

	$scope.lock = function (event) {
		var electionEventLockedDiff = 0;
		var idsToLock = _.map($scope.listView.selectedItems, 'resourceId');
		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to lock the {{electionEventsCount}} selected election event(s)?',
			),
			{
				electionEventsCount: idsToLock.length,
			},
		);
		var confirm = modal.confirm(
			translationService.gettext('Lock election event(s)'),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				ElectionEvent.update(
					{
						fieldName: 'lock',
					},
					{
						idsToLock: idsToLock,
						ignoreDeleted: true,
						ignoreNotBoundToLockedEntities: true,
					},
					function (data) {
						electionEventLockedDiff =
							idsToLock.length -
							data.numberOfEntitiesNotFound -
							data.numberOfEntitiesNotReady;
						var lockMessage =
							electionEventLockedDiff > 0
								? translationService.getString(
									translationService.gettext(
										'{{locked}} out of {{total}} election event(s) locked.',
									),
									{
										locked: electionEventLockedDiff,
										total: idsToLock.length,
									},
								)
								: translationService.getString(
									translationService.gettext(
										'No election events were locked.',
									),
								);
						if (data.numberOfEntitiesNotReady > 0) {
							_.remove($scope.listView.selectedItems, function (item) {
								return !_.includes(data.idsNotReady, item.resourceId);
							});
							lockMessage +=
								' ' +
								translationService.getString(
									translationService.gettext(
										'Please make sure that you have added a locked administration board.',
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
};
