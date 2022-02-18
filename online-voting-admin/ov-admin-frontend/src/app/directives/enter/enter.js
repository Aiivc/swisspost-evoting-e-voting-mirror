/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($rootScope) {
	'use strict';

	return function (scope, element, attrs) {
		element.bind('keydown keypress', function (event) {
			if (event.which === 13 && scope.$eval(attrs.ngModel)) {
				$rootScope.safeApply(function () {
					scope.$eval(attrs.ovEnter || attrs.ngClick, {
						$event: event,
					});
				});
				event.preventDefault();
			}
		});
	};
};
