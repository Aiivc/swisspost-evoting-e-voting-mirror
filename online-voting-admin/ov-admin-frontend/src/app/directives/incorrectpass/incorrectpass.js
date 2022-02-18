/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	return {
		restrict: 'A',
		require: '?ngModel',
		link: function (scope, element, attrs, ctrl) {
			ctrl.$parsers.push(function (inputValue) {
				ctrl.$setValidity('incorrect-password', true);
				return inputValue;
			});
		},
	};
};
