/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	return {
		restrict: 'A',
		link: function (scope, elem) {
			// set up event handler on the form element
			scope.$on('errorFound', function (evt, args) {
				// find the first invalid element
				var firstInvalid = elem[0].querySelector('.ng-invalid');

				if (args && args.ignoreParent) {
					firstInvalid = elem.find('ng-form');
					firstInvalid = firstInvalid[0].querySelector('.ng-invalid');
				} else if (
					firstInvalid &&
					firstInvalid.tagName.toLowerCase() === 'ng-form'
				) {
					firstInvalid = firstInvalid.querySelector('.ng-invalid');
				}

				// if we find one, set focus
				if (firstInvalid) {
					firstInvalid.focus();
				}
			});
		},
	};
};
