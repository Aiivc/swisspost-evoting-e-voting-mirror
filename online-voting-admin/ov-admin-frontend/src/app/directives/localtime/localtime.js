/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
var _ = require('lodash');
var moment = require('moment');

module.exports = function () {
	'use strict';

	return {
		restrict: 'E',
		templateUrl: 'app/directives/localtime/localtime.html',
		scope: {
			date: '=',
			time: '=',
			timeZone: '=',
		},
		link: function ($scope) {
			function getLocalDate() {
				if ($scope.date && $scope.time) {
					var localDate = moment(
						$scope.date + ' ' + $scope.time + $scope.timeZone,
						['DD/MM/YYYY HH:mmZ', 'D/M/YYYY HH:mmZ'],
						true,
					);
					$scope.localTime = localDate.isValid()
						? localDate.format('HH:mm')
						: '';
					$scope.localDate =
						localDate.isValid() &&
						localDate.format('DD/MM/YYYY') !== $scope.date &&
						localDate.format('D/M/YYYY') !== $scope.date
							? localDate.format('DD/MM/YYYY')
							: '';
				} else {
					$scope.localTime = $scope.localDate = '';
				}
			}

			$scope.$watchGroup(['date', 'time', 'timeZone'], getLocalDate);
		},
	};
};
