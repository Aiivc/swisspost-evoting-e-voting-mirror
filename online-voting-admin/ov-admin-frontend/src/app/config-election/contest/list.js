/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$stateParams,
	$timeout,
	navigation,
	Contest,
	Datatable,
	modal,
	toast,
	translationService,
	contestService,
	contestConstants,
	$mdMenu,
	configElectionConstants,
) {
	'use strict';

	var _ = require('lodash');

	$scope.electionEventId = $stateParams.electionEventId;
	$scope.fabMenu = {
		isOpen: false,
		tooltipVisible: false,
	};

	$scope.$watch('fabMenu.isOpen', function (isOpen) {
		if (isOpen) {
			$timeout(function () {
				$scope.fabMenu.tooltipVisible = $scope.fabMenu.isOpen;
			}, 400);
		} else {
			$scope.fabMenu.tooltipVisible = $scope.fabMenu.isOpen;
		}
	});

	$scope.openMenu = function ($mdMenu, ev) {
		$mdMenu.open(ev);
	};

	$scope.contestFabMenuItems = [
		{
			name: translationService.gettext('Options'),
			link: contestConstants.OPTIONS,
			id: contestConstants.OPTIONS,
			icon: 'assets/icons/list.svg',
		},
		{
			name: translationService.gettext('List and Candidates'),
			link: contestConstants.LC,
			id: contestConstants.LC,
			icon: 'assets/icons/list.svg',
		},
	];

	$scope.listView = {
		resource: Contest.get,
		filters: {
			electionEventId: $stateParams.electionEventId,
		},
		columns: [
			{
				name: 'title',
				header: translationService.gettext('Title'),
				template:
					'<a ui-sref="contest-edit({ electionEventId: item.electionEventId, contestType: item.template , contest: item.resourceId })">{{item.title}}</a>',
			},
			{
				name: 'type',
				header: translationService.gettext('Type'),
				template: '<span>{{item.template | translate}}</span>',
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

	$scope.delete = function (event) {
		var idsToRemove = _.map($scope.listView.selectedItems, 'resourceId');

		Contest.hasBindings(
			{
				electionEventId: $stateParams.electionEventId,
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage = translationService.getString(
					translationService.gettext(
						'Do you really want to delete the {{contestsCount}} selected contest(s)?',
					),
					{
						contestsCount: idsToRemove.length,
					},
				);
				if (data.hasBindings) {
					var bindingsWaring = translationService.getString(
						translationService.gettext(
							'Some of the chosen contests are connected to one or more entities.',
						),
					);
					warningMessage = bindingsWaring + ' ' + warningMessage;
				}
				var confirm = modal.confirm(
					translationService.gettext('Delete contest(s)'),
					warningMessage,
					event,
				);
				modal.show(confirm).then(
					function () {
						contestService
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
									toast.simple(
										translationService.gettext(
											'Some contest(s) could not be deleted due to locks.',
										),
										translationService.gettext('OK'),
									);
								} else {
									$scope.listView.selectedItems = [];
									toast.show(translationService.gettext('Contest(s) deleted'));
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
		var contestLockedDiff = 0;
		var idsToLock = _.map($scope.listView.selectedItems, 'resourceId');
		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to lock the {{contestsCount}} selected contest(s)?',
			),
			{
				contestsCount: idsToLock.length,
			},
		);
		var confirm = modal.confirm(
			translationService.gettext('Lock contest(s)'),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				Contest.update(
					{
						electionEventId: $stateParams.electionEventId,
						key: 'lock',
					},
					{
						idsToLock: idsToLock,
						ignoreDeleted: true,
						ignoreMissingFields: true,
					},
					function (data) {
						contestLockedDiff =
							idsToLock.length -
							data.numberOfEntitiesNotFound -
							data.numberOfEntitiesNotReady;
						var lockMessage =
							contestLockedDiff > 0
								? translationService.getString(
								translationService.gettext(
									'{{locked}} out of {{total}} contest(s) locked.',
								),
								{
									locked: contestLockedDiff,
									total: idsToLock.length,
								},
								)
								: translationService.gettext('No contests were locked.');
						if (data.numberOfEntitiesNotReady > 0) {
							_.remove($scope.listView.selectedItems, function (item) {
								return !_.includes(data.idsNotReady, item.resourceId);
							});
							lockMessage +=
								' ' +
								translationService.gettext(
									'Please make sure that you have defined questions or lists/candidates in the contests.',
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
