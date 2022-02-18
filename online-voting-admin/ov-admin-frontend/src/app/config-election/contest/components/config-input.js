/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	'ngInject';

	return {
		restrict: 'EA',
		transclude: true,
		scope: {
			data: '=ngModel',
			form: '=',
			label: '@',
			name: '@',
			placeholder: '@',
			min: '@?',
			disabled: '=?',
		},
		templateUrl: 'app/config-election/contest/components/config-input.tpl.html',
		link: function (scope, attr) {
			scope.min = attr.min || 0;
		},
	};
};
