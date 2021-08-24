/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($mdSticky) {
	'use strict';

	return {
		restrict: 'A',
		link: function (scope, element, attrs) {
			//var stickyClone = $compile(element[0])(scope);// NOSONAR
			if (attrs.ovSticky) {
				var stickyWrapper = angular.element(
					document.querySelector(attrs.ovSticky),
				);
				var stickyClone = angular.copy(stickyWrapper.find('md-tabs'));
				console.log('find', stickyClone, stickyWrapper);
				stickyClone.css('width', element[0].clientWidth + 'px');
				//$(element).css('width', scope.rowHeight + "px");// NOSONAR
				//stickyClone = $compile(stickyClone)(scope);// NOSONAR
				//stickyClone = $compile('<div>111</div>')(scope);// NOSONAR
				console.log('scope', scope, element, element.prop('offsetHeight'));
				$mdSticky(scope, element, stickyClone);
			} else {
				$mdSticky(scope, element);
			}
		},
	};
};
