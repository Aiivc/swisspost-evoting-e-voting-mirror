/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
var moment = require('moment');

module.exports = function () {
	'use strict';

	return {
		restrict: 'A',
		require: 'ngModel',
		link: function ($scope, $element, attrs, ctrl) {
			ctrl.$parsers.push(function (inputValue) {
				var havedata = inputValue && inputValue.trim().length > 0;
				if (attrs.required) {
					ctrl.$setValidity('required', havedata);
				}
				if (havedata) {
					ctrl.$setValidity(
						'time',
						moment(inputValue, 'HH:mm', true).isValid(),
					);
					ctrl.$setValidity('electionEventDateFrom', true);
					ctrl.$setValidity('electionEventDateTo', true);
				}
				return inputValue;
			});
		},
	};
};
