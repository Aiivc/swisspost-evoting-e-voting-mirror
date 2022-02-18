/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	return {
		require: 'ngModel',
		link: function (scope, element, attrs, ngModelCtrl) {
			ngModelCtrl.$setDirty = angular.noop;
		},
	};
};
