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
						'date',
						moment(inputValue, 'D/M/YYYY', true).isValid(),
					);
					ctrl.$setValidity('electionEventDateFrom', true);
					ctrl.$setValidity('ballotBox.dateTo.after.election.dateTo', true);
				}
				return inputValue;
			});
		},
	};
};
