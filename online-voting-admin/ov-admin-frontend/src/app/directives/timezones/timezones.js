/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
var _ = require('lodash');
var moment = require('moment-timezone');

module.exports = function () {
	'use strict';

	return {
		restrict: 'E',
		require: 'ngModel',
		templateUrl: 'app/directives/timezones/timezones.html',
		link: function ($scope) {
			function getTimeZones() {
				var timezoneMap = [];
				_.forEach(moment.tz.names(), function (zoneName) {
					var tz = moment.tz(zoneName);
					if (!_.includes(timezoneMap, tz.format('Z'))) {
						timezoneMap.push(tz.format('Z'));
					}
				});
				timezoneMap.sort(function (a, b) {
					return parseInt(a.replace(':', '')) - parseInt(b.replace(':', ''));
				});
				return timezoneMap;
			}

			function getTimeZone(current) {
				return current ? current : moment.tz(moment.tz.guess()).format('Z');
			}

			$scope.timeZones.values = getTimeZones();
			$scope.$watch('data.timeZone', function (newVal) {
				$scope.data.timeZone = getTimeZone(newVal);
			});
		},
	};
};
