/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($compile) {
	'use strict';

	return {
		restrict: 'E',
		require: 'ngModel',
		scope: {},
		link: function ($scope, $element, $attr) {
			var template =
				$attr.template || '<span>{{item.' + $attr.column + '}}</span>';
			$element.replaceWith($compile(template)($scope.$parent));
		},
	};
};
