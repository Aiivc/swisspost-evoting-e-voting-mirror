/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$state,
	$stateParams,
	$timeout,
	navigation,
	VotingCardSet,
	votingCardSetService,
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
		resource: VotingCardSet.get,
		filters: {
			electionEventId: $stateParams.electionEventId,
		},
		columns: [
			{
				name: 'title',
				header: translationService.gettext('Title'),
				template:
					'<a ui-sref="voting-card-set-edit({ electionEventId: item.electionEventId, votingCardSet: item.resourceId })">{{item.title}}</a>',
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

	$scope.lock = function (event) {
		entityLockService.lock(
			'voting card set',
			'voting card sets',
			$stateParams.electionEventId,
			$scope.listView.selectedItems,
			VotingCardSet,
			event,
		);
	};

	$scope.delete = function (event) {
		var idsToRemove = _.map($scope.listView.selectedItems, 'resourceId');
		var confirm = modal.confirm(
			translationService.gettext('Delete voting card set(s)'),
			translationService.getString(
				translationService.gettext(
					'Do you really want to delete the {{votingCardSetsCount}} selected voting card set(s)?',
				),
				{
					votingCardSetsCount: idsToRemove.length,
				},
			),
			event,
		);
		modal.show(confirm).then(
			function () {
				votingCardSetService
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
										'Some voting card set(s) could not be deleted due to locks.',
									),
									translationService.gettext('OK'),
								);
							}, 0);
						} else {
							$scope.listView.selectedItems = [];
							toast.show(
								translationService.gettext('Voting card set(s) deleted'),
							);
						}
						$scope.listView.dt.data.reload();
					});
			},
			function () {
				// do nothing
			},
		);
	};
};
