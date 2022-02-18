/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	User,
	translationService,
	userService,
	modal,
	toast,
) {
	'use strict';

	$scope.listView = {
		resource: User.get,
		filters: {
			status: $scope.filterActive,
		},
		columns: [
			{
				name: 'username',
				header: translationService.gettext('Username'),
				template:
					'<a ui-sref="user-edit({ user: item.id })">{{item.username}}</a>',
			},
			{
				name: 'firstName',
				header: translationService.gettext('First name'),
			},
			{
				name: 'lastName',
				header: translationService.gettext('Last name'),
			},
			{
				name: 'role',
				header: translationService.gettext('Role'),
				template:
					'<a ng-if="item.role==\'ADMIN\'" translate>Administrator</a>' +
					'<a ng-if="item.role==\'BLOCKER\'" translate>Voting card blocker</a>' +
					'<a ng-if="item.role==\'ELECTORALOFFICER\'" translate>Electoral officer</a>',
			},
			{
				name: 'enabled',
				header: translationService.gettext('Status'),
				template:
					'<md-icon md-svg-src="assets/icons/check.svg" aria-label="{{\'Active\'|translate}}" class="text-success" ng-if="item.enabled === true"></md-icon>' +
					'<md-icon md-svg-src="assets/icons/close.svg" aria-label="{{\'Inactive\'|translate}}" class="text-error" ng-if="item.enabled === false"></md-icon>',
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
		var idsToRemove = _.map($scope.listView.selectedItems, 'id');

		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to delete the {{usersCount}} selected user(s)?',
			),
			{usersCount: idsToRemove.length},
		);
		var confirm = modal.confirm(
			translationService.gettext('Delete user(s)'),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				userService.remove(idsToRemove).then(function (data) {
					$scope.listView.selectedItems = [];
					toast.show(translationService.gettext('User(s) deleted'));
					$scope.listView.dt.data.reload();
				});
			},
			function () {
				// do nothing
			},
		);
	};
};
