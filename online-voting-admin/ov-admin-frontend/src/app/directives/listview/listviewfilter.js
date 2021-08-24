/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$sce,
	$interpolate,
	$stateParams,
	Datatable,
	navigation,
	translationService,
) {
	'use strict';

	var _ = require('lodash');

	return {
		restrict: 'E',
		require: 'ngModel',
		transclude: true,
		templateUrl: 'app/directives/listview/listviewfilter.html',
		scope: {
			lv: '=ngModel',
			searchPlaceholder: '=',
		},

		link: function ($scope, $element, $attr) {
			$element.attr('tabindex', -1);

			$scope.lv.filter = {
				search: $stateParams.search,
				searchApplied: '',
			};
			//$scope.lv.filters = {}; // NOSONAR
			if ($attr.filters) {
				$attr.filters.split(',').forEach(function (x) {
					if ($stateParams[x]) {
						$scope.lv.filters[x] = $stateParams[x];
					}
				});
			}

			$scope.lv.filtersApplied = [];
			$scope.lv.isFiltered = false;

			$scope.searchPlaceholder = $scope.searchPlaceholder
				? $scope.searchPlaceholder
				: translationService.gettext('Search');

			$scope.search = function () {
				$scope.lv.filter.searchApplied = '';
				$scope.lv.filtersApplied.length = 0;
				$scope.lv.selectedItems = [];
				var newFilters = {};

				if ($scope.lv.filter.search) {
					$scope.lv.isFiltered = true;
					$scope.lv.filter.searchApplied = $scope.lv.filter.search;
					newFilters.search = $scope.lv.filter.search;
				}
				_.each($scope.lv.filters, function (value, filterName) {
					if (value) {
						$scope.lv.isFiltered = true;
						newFilters[filterName] = newFilters[filterName]
							? newFilters[filterName]
							: value;
						$scope.lv.filtersApplied.push({
							name: filterName,
							description: filterName + ':' + value,
						});
					}
				});

				if (!$scope.lv.dt) {
					$scope.lv.initialize(newFilters);
				} else {
					$scope.lv.dt.search.go(newFilters);
				}

				// update navigation
				navigation.saveStateData(newFilters);
			};

			$scope.$watch('lv.filter.search', function (nVal, oVal) {
				if (nVal !== oVal && nVal.trim()) {
					$scope.search();
				}
			});

			$scope.removeFilter = function (name) {
				$scope.lv.filters[name] = '';
				$scope.search();
			};
		},
	};
};
