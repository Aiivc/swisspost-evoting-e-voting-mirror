/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	return {
		restrict: 'A',
		link: function (scope, elem, attrs) {
			attrs.$observe('ovFieldName', function (ovFieldName) {
				if (ovFieldName) {
					attrs.$set('name', ovFieldName);
				}
			});
		},
	};
};
