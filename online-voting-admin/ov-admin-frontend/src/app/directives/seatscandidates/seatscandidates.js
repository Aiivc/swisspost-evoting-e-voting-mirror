/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	return {
		require: 'ngModel',
		link: function (scope, elem, attr, ngModel) {
			ngModel.$parsers.unshift(function (value) {
				ngModel.$setValidity(
					'candidates',
					value >= scope.getMaxCandidatesLength(),
				);
				return value;
			});
		},
	};
};
