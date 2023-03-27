/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/*jshint maxparams: 13 */

import dialogCustomProgressTemplateTemplate from '../dialogs/dialog-custom-progress-template.html';

export default angular
	.module('home-manage', [])
	.controller('home-manage', function (
		$rootScope,
		$scope,
		$state,
		$mdDialog,
		$mdToast,
		toastCustom,
		sessionService,
		$q,
		endpoints,
		$http,
		settler,
		gettextCatalog,
		ErrorsDict,
		entitiesCounterService,
		uploadZip
	) {
		'use strict';

		const refreshElectionEventsState = 'refresh-election-events';
		$scope.data = {};
		$scope.administrationBoardsList = {};

		// set state to be used in the HTML template
		$scope.state = $state.current.name;
		$rootScope.$on('$stateChangeSuccess', function (event, toState) {
			$scope.state = toState.name;
		});

		/*
		Launch the endpoint responsible for synchronizing the application status
		*/
		$scope.synchronize = function () {
			sessionService.startSync();
			$scope.errors = {};

			const URLsToSynchronize = [
				endpoints.host() + endpoints.preconfiguration
			];

			try {
				$q.allSettled(
					URLsToSynchronize.map(function (URL) {
						return $http.post(URL);
					}),
				).then(function (responses) {
					sessionService.stopSync();
					$rootScope.$broadcast(refreshElectionEventsState);
					const settled = settler.settle(responses);
					if (settled.ok) {
						$scope.listAdminBoards();
						entitiesCounterService.getTheMainItemsCount();
					}
					if (settled.error) {
						$scope.errors.synchronizeFailed = true;
						$mdDialog.show(
							$mdDialog.customAlert({
								locals: {
									title: gettextCatalog.getString('Preconfigure'),
									content: gettextCatalog.getString(
										'Only the Setup SDM can preconfigure an election.',
									),
								},
							}),
						);
					}
				});
			} catch (e) {
				$rootScope.$broadcast(refreshElectionEventsState);
				sessionService.stopSync();
				$scope.data.message = e;
			}
		};

		$scope.import = function (input) {
			const url = endpoints.host() + endpoints.import;

			$scope.title = gettextCatalog.getString('Importing...');

			$mdDialog.show({
				scope: $scope,
				preserveScope: true,
				template: dialogCustomProgressTemplateTemplate,
				escapeToClose: false,
				parent: angular.element(document.body),
			});

			uploadZip.upload(url, input.files[0])
				.then(function (_res) {
					$mdDialog.hide();
					$mdToast.show(
						toastCustom.topCenter(
							gettextCatalog.getString('Data imported successfully'),
							'success',
						),
					);
				})
				.catch(function (e) {
					$mdDialog.hide();
					if (e.data.error === '4005') {
						$mdDialog.show(
							$mdDialog.customAlert({
								locals: {
									title: gettextCatalog.getString('Data has not been imported'),
									content: gettextCatalog.getString(ErrorsDict(e.data.error)),
								},
							}),
						);
					} else {
						$mdToast.show(
							toastCustom.topCenter(
								`${gettextCatalog.getString('Import')}: ${gettextCatalog.getString('Something went wrong. Contact with Support')}. ${gettextCatalog.getString('Error code')}: ${e.data.error}, ${gettextCatalog.getString(ErrorsDict(e.data.error))}`,
								'error'
							),
						);
					}
				})
				.finally(function () {
					$rootScope.$broadcast(refreshElectionEventsState);
					$scope.listAdminBoards();
					entitiesCounterService.getTheMainItemsCount();
				});
		};

		$scope.listAdminBoards = function () {
			$scope.errors = {};

			$http.get(endpoints.host() + endpoints.adminBoardList).then(
				function (response) {
					const data = response.data;
					try {
						sessionService.setAdminBoards(data.result);
						$scope.administrationBoardsList = data.result;
						$scope.checkAutoSynch();
					} catch (e) {
						console.log(e);
						$scope.data.message = e.message;
						$scope.errors.administrationBoardsFailed = true;
					}
				},
				function () {
					$scope.errors.administrationBoardsFailed = true;
				},
			);
		};

		let alreadySync = false;

		$scope.checkAutoSynch = function () {
			if (sessionService.isSync()) {
				alreadySync = true;
			}

			// perform auto-sync if needed

			if (
				!alreadySync &&
				(!$scope.administrationBoardsList ||
					$scope.administrationBoardsList.length === 0)
			) {
				alreadySync = true;
				$scope.synchronize();
			}
		};

		$scope.isPreconfigureEnabled = function () {
			return sessionService.isSetupMode();
		};

		$scope.listAdminBoards();
	});
