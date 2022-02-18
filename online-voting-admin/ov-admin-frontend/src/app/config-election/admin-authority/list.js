/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$state,
	$stateParams,
	navigation,
	toast,
	modal,
	AdminAuthority,
	adminAuthorityService,
	translationService,
	configElectionConstants,
) {
	'use strict';

	var _ = require('lodash');

	$scope.errors = {};

	$scope.listView = {
		resource: AdminAuthority.get,
		columns: [
			{
				name: 'title',
				header: translationService.gettext('Title'),
				template:
					'<a ui-sref="admin-authority-edit({ adminAuthority: item.resourceId })">{{item.title}}</a>',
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

		AdminAuthority.hasBindings(
			{
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage = translationService.getString(
					translationService.gettext(
						'Do you really want to delete the {{adminAuthorityCount}} selected administration board(s)?',
					),
					{
						adminAuthorityCount: idsToRemove.length,
					},
				);
				if (data.hasBindings) {
					var bindingsWaring = translationService.gettext(
						'Some of the chosen administration boards are connected to one or more election events.',
					);
					warningMessage = [bindingsWaring, warningMessage].join(' ');
				}
				var confirm = modal.confirm(
					translationService.gettext('Delete administration board(s)'),
					warningMessage,
					event,
				);
				modal.show(confirm).then(
					function () {
						adminAuthorityService
							.remove(idsToRemove, true)
							.then(function (response) {
								var numberOfLockedEntities =
									response.data.numberOfLockedEntities;

								if (numberOfLockedEntities > 0) {
									_.remove($scope.listView.selectedItems, function (item) {
										return item.status !== 'Locked';
									});
									toast.simple(
										translationService.gettext(
											'Some administration board(s) could not be deleted due to locks.',
										),
										translationService.gettext('OK'),
									);
								} else {
									$scope.listView.selectedItems = [];
									toast.show(
										translationService.gettext(
											'Administration board(s) deleted',
										),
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
		var adminAuthorityLockedDiff = 0;
		var idsToLock = _.map($scope.listView.selectedItems, 'resourceId');
		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to lock the {{adminAuthorityCount}} selected administration board(s)?',
			),
			{
				adminAuthorityCount: idsToLock.length,
			},
		);
		var confirm = modal.confirm(
			translationService.gettext('Lock administration board(s)'),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				AdminAuthority.update(
					{
						key: 'lock',
					},
					{
						idsToLock: idsToLock,
						ignoreDeleted: true,
					},
					function (data) {
						$scope.listView.selectedItems = [];
						adminAuthorityLockedDiff =
							idsToLock.length - data.numberOfEntitiesNotFound;
						toast.show(
							adminAuthorityLockedDiff +
							' ' +
							translationService.getString(
								translationService.gettext('administration board(s) locked'),
							),
						);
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
