/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
var _ = require('lodash');

module.exports = function (
	Datatable,
	$stateParams,
	$timeout,
	navigation,
	toast,
	gettext,
	$rootScope,
) {
	'use strict';

	return {
		restrict: 'E',
		require: 'ngModel',
		templateUrl: 'app/directives/listview/listview.html',
		scope: {
			lv: '=ngModel',
		},

		link: function ($scope, $element) {
			$element.attr('tabindex', -1);

			$scope.lv.globalSelection = false;
			$scope.lv.selectedItems = [];

			// extract pagesize from querystring
			var ps = parseInt($stateParams.pagesize, 10);
			$scope.pageSize = !isNaN(ps) ? ps : 10;
			$scope.pageSizes = [10, 25, 50];

			// extract page number from querystring
			var pn = parseInt($stateParams.page, 10);
			$scope.page = !isNaN(pn) ? pn : 1;

			// extract filters from querystring
			var filters = $scope.lv.filters || {};
			if ($stateParams.search) {
				filters['search'] = $stateParams.search;
			}
			_.each($scope.lv.filters, function (value, filterName) {
				if ($stateParams[filterName]) {
					filters[filterName] = $stateParams[filterName];
				}
			});

			// extract sorting from querystring
			$scope.sort = {
				id: $stateParams.sortc || $scope.lv.columns[0].name,
				dir: $stateParams.sortd || 'ASC',
			};

			var initialize = ($scope.lv.initialize = function (newFilters) {
				// create datatable instance

				// set initialization
				$scope.lv.isInitialized = true;

				var dt = ($scope.lv.dt = $scope.dt = Datatable({
					resource: $scope.lv.resource,
					clientPagination: false,
					maxPages: 5,
					size: $scope.pageSize,
					page: $scope.page,
					orderBy: {
						orderFieldName: $scope.sort.id,
						orderDirection: $scope.sort.dir,
					},
					filters: newFilters ? newFilters : filters,

					beforeLoad: function () {
						$scope.lv.isTableLoading = true;
					},
					onSuccess: function (results) {
						$scope.lv.noData = false;
						$scope.lv.isTableLoading = false;

						if (!results || results.length <= 0) {
							//
							if (dt.page.pageNumber() > 1) {
								$scope.setPage(1);
							}
							if (dt.data.total() !== 0) {
								return;
							}
							$scope.lv.noResults = true;
							if (!$scope.lv.isFiltered) {
								$scope.lv.noData = true;
							} else {
								toast.show(gettext('No results were found.'));
							}
						} else {
							var selectedIds = _.map($scope.lv.selectedItems, 'resourceId');

							_(results)
								.keyBy('resourceId')
								.at(selectedIds)
								.each(
									_.ary(
										_.partialRight(_.assign, {
											selected: true,
										}),
										1,
									),
								);

							$scope.lv.noResults = false;
							$scope.lv.globalSelection = _.every(results, 'selected');
							$rootScope.$broadcast('handleListResults');
						}
					},
					onError: function (response) {
						$scope.lv.isTableLoading = false;
						$scope.lv.noData = true;
						$scope.lv.noResults = true;
						if ($scope.lv.handleErrors) {
							$scope.lv.handleErrors(response);
						}
					},
					onComplete: function () {
						// do nothing for now
					},
				}));
			});

			if (!$scope.lv.skipInitialization) {
				initialize();
			}

			$scope.orderBy = function (id) {
				if ($scope.sort.id !== id) {
					$scope.sort.id = id;
					$scope.sort.dir = 'ASC';
				} else {
					$scope.sort.dir = $scope.sort.dir === 'ASC' ? 'DESC' : 'ASC';
				}
				$scope.dt.data.orderBy($scope.sort.id, $scope.sort.dir);

				if (!$scope.lv.skipNavigation) {
					// update navigation
					navigation.saveStateData({
						sortc: $scope.sort.id,
						sortd: $scope.sort.dir,
					});
				}
			};

			$scope.isOrder = function (id, dir) {
				return $scope.sort.id === id && $scope.sort.dir === dir;
			};

			$scope.setPageSize = function (pageSize) {
				if ($scope.lv.dt && pageSize !== $scope.lv.dt.data.getSize()) {
					$scope.lv.dt.data.setSize(pageSize);

					if (!$scope.lv.skipNavigation) {
						navigation.saveStateData({
							pagesize: pageSize,
							page: 1,
						});
					}
				}
			};

			$scope.setPage = function (page) {
				$scope.lv.dt.page.set(page);
				if (!$scope.lv.skipNavigation) {
					navigation.saveStateData({
						page: page,
					});
				}
			};

			$scope.nextPage = function () {
				if (!$scope.lv.skipNavigation) {
					navigation.saveStateData({
						page: $scope.lv.dt.page.pageNumber() + 1,
					});
				}
				$scope.lv.dt.page.next();
			};

			$scope.prevPage = function () {
				if (!$scope.lv.skipNavigation) {
					navigation.saveStateData({
						page: $scope.lv.dt.page.pageNumber() - 1,
					});
				}
				$scope.lv.dt.page.prev();
			};

			$scope.select = function (item) {
				if (item.selected) {
					_.remove($scope.lv.selectedItems, function (n) {
						return n.resourceId === item.resourceId;
					});
				} else {
					$scope.lv.selectedItems.push(item);
				}
				$timeout(function () {
					$scope.lv.globalSelection = _.every($scope.dt.data.get(), 'selected');
				}, 0);
			};

			$scope.globalSelect = function () {
				_.each($scope.dt.data.get(), function (d) {
					var exists = !_.isEmpty(
						_.filter($scope.lv.selectedItems, {
							resourceId: d.resourceId,
						}),
					);

					if ($scope.lv.globalSelection && !exists) {
						$scope.lv.selectedItems.push(d);
					} else if (!$scope.lv.globalSelection && exists) {
						_.remove($scope.lv.selectedItems, function (n) {
							return n.resourceId === d.resourceId;
						});
					}

					d.selected = $scope.lv.globalSelection;
				});
			};
		},
	};
};
