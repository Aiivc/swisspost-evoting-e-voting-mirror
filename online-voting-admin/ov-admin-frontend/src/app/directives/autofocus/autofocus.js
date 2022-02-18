/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($timeout) {
	'use strict';

	return {
		restrict: 'AC',
		link: function ($scope, $element, $attrs) {
			var dom = $element[0];
			var focus = function (condition) {
				if (condition) {
					$timeout(function () {
						dom.focus();
					}, $scope.$eval($attrs.focusDelay) || 0);
				}
			};

			if ($attrs.autoFocus) {
				$scope.$watch($attrs.autoFocus, focus);
			} else {
				focus(true);
			}
		},
	};
};
