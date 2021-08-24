/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$timeout,
	$stateParams,
	navigation,
	ElectoralAuthority,
	electoralAuthorityService,
	Datatable,
	modal,
	toast,
	translationService,
	configElectionConstants,
	entityLockService,
) {
	'use strict';

	var _ = require('lodash');

	// are we in selection mode?
	$scope.selectionMode = $stateParams.select;
	$scope.electionEventId = $stateParams.electionEventId;

	$scope.listView = {
		resource: ElectoralAuthority.get,
		filters: {
			electionEventId: $stateParams.electionEventId,
		},
		columns: [
			{
				name: 'title',
				header: translationService.gettext('Title'),
				template:
					'<a ui-sref="electoral-authority-edit({ electionEventId: item.electionEventId, electoralAuthority: item.resourceId })">{{item.title}}</a>',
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

		ElectoralAuthority.hasBindings(
			{
				electionEventId: $stateParams.electionEventId,
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage = translationService.getString(
					translationService.gettext(
						'Do you really want to delete the {{electoralAuthoritiesCount}} selected electoral authority(ies)?',
					),
					{
						electoralAuthoritiesCount: idsToRemove.length,
					},
				);
				if (data.hasBindings) {
					var bindingsWaring = translationService.getString(
						translationService.gettext(
							'Some of the chosen electoral authorities are connected to one or more entities.',
						),
					);
					warningMessage = [bindingsWaring, warningMessage].join(' ');
				}
				var confirm = modal.confirm(
					translationService.getString(
						translationService.gettext('Delete electoral authority(ies)'),
					),
					warningMessage,
					event,
				);
				modal.show(confirm).then(
					function () {
						electoralAuthorityService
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
										translationService.getString(
											translationService.gettext(
												'Some electoral authority(ies) could not be deleted due to locks.',
											),
										),
										translationService.getString(
											translationService.gettext('OK'),
										),
									);
								} else {
									$scope.listView.selectedItems = [];
									toast.show(
										translationService.getString(
											translationService.gettext(
												'Electoral authority(ies) deleted',
											),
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
		entityLockService.lock(
			'electoral authority',
			'electoral authorities',
			$stateParams.electionEventId,
			$scope.listView.selectedItems,
			ElectoralAuthority,
			event,
		);
	};
};
