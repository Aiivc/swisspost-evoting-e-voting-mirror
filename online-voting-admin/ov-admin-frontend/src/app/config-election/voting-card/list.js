/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$stateParams,
	$http,
	navigation,
	toast,
	modal,
	gettext,
	votingCardService,
	VotingCard,
	translationService,
) {
	'use strict';

	var _ = require('lodash');
	var saveAs = require('filesaver');
	var moment = require('moment');

	$scope.electionEventId = $stateParams.electionEventId;
	$scope.searchPlaceholder = translationService.gettext(
		'Search by Voting Card ID',
	);

	$scope.listView = {
		resource: VotingCard.search,
		filters: {
			electionEventId: $stateParams.electionEventId,
		},
		columns: [
			{
				name: 'resourceId',
				header: translationService.gettext('Title'),
				classes: 'w-20',
				noSorting: true,
			},
			{
				name: 'votingCardSetId',
				header: translationService.gettext('Related Voting Card Set'),
				classes: 'w-35',
				noSorting: true,
			},
			{
				name: 'status',
				header: translationService.gettext('Status'),
				template: '<span>{{item.status|vcStatus:true | translate}}</span>',
				classes: 'w-20',
				noSorting: true,
			},
			{
				name: 'details',
				header: translationService.gettext('Details'),
				template:
					'<span>{{item.statusDetails|vcStatus:true | translate}}</span>',
				classes: 'w-20',
				noSorting: true,
			},
		],
		handleErrors: function (response) {
			if (
				_.some(response.data.errors, {
					code: 'error.connecting.to.voting.portal',
				})
			) {
				toast.show(gettext('Error connecting to the voting portal.'));
			}
		},
		skipInitialization: !angular.isDefined($stateParams.search),
		showEmptyTable: true,
	};

	$scope.block = function (event) {
		var votingCardsBlockedDiff = 0;
		var idsToBlock = _.map($scope.listView.selectedItems, 'resourceId');
		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to block the {{votingCardsCount}} selected voting card(s)?',
			),
			{
				votingCardsCount: idsToBlock.length,
			},
		);
		var confirm = modal.confirm(
			translationService.gettext('Block voting card(s)'),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				VotingCard.block(
					{
						key: 'block',
						electionEventId: $stateParams.electionEventId,
					},
					{
						idsToBlock: idsToBlock,
					},
					function (response) {
						if (response.numberOfEntitiesNotBlocked > 0) {
							votingCardsBlockedDiff =
								idsToBlock.length - response.numberOfEntitiesNotBlocked;
							_.remove($scope.listView.selectedItems, function (item) {
								return !_.includes(response.idsNotBlocked, item.resourceId);
							});

							var blockMessage =
								votingCardsBlockedDiff > 0
									? translationService.getString(
										translationService.gettext(
											'{{locked}} out of {{total}} voting card(s) blocked.',
										),
										{
											locked: votingCardsBlockedDiff,
											total: idsToBlock.length,
										},
									)
									: translationService.gettext('No voting cards were blocked.');
							toast.simple(blockMessage, translationService.gettext('OK'));
						} else {
							$scope.listView.selectedItems.length = 0;
							toast.show(
								translationService.gettext(
									'The selected voting card(s) were successfully blocked.',
								),
							);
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

	function downloadInactiveDialogController($scope, modal) {
		$scope.cancelDownload = function () {
			modal.cancel();
		};
	}

	var requestInactiveVCs = null;

	function abortRequest() {
		return requestInactiveVCs && requestInactiveVCs.abort();
	}

	$scope.downloadInactive = function (ev) {
		modal
			.show({
				templateUrl: 'app/templates/downloadInactiveDialog.html',
				targetEvent: ev,
				clickOutsideToClose: false,
				escapeToClose: false,
				controller: downloadInactiveDialogController,
			})
			.then(
				function () {
					// do nothing
				},
				function () {
					abortRequest();
				},
			);

		(requestInactiveVCs = votingCardService.getInactiveVCs(
			$stateParams.electionEventId,
		))
			.then(
				function (inactiveVCs) {
					var csvData = new Blob([inactiveVCs.data.replace(/\n/g, '\r\n')], {
						type: 'application/csv;charset=utf-8',
					});
					var csvFilename =
						'inactive_voting_cards_' +
						moment().format('YYYY-MM-DD_HH-mm-ss') +
						'.csv';
					saveAs(csvData, csvFilename);
				},
				function (response) {
					if (response.status !== -1) {
						toast.simple(
							translationService.gettext(
								'Error downloading. Please try again later.',
							),
							translationService.gettext('OK'),
						);
					}
				},
			)
			.finally(function () {
				modal.hide();
			});
	};

	// Auto select when result is 1
	$scope.$on('handleListResults', function () {
		var data = $scope.listView.dt.data.get();
		if (
			data &&
			$scope.listView.dt.data.total() === 1 &&
			data[0].status !== 'BLOCKED'
		) {
			$scope.listView.globalSelection = true;
			data[0].selected = true;
			$scope.listView.selectedItems.length = 0;
			$scope.listView.selectedItems.push(data[0]);
		}
	});
};
