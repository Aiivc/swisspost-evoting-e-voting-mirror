/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	var saveAs = require('filesaver');

	return {
		restrict: 'A',
		scope: {
			download: '=',
		},
		link: function (scope, element) {
			element.bind('click', function () {
				var data = new Blob([scope.download], {
					type: 'text/plain;charset=utf-8',
				});
				saveAs(data, 'log.txt');
			});
		},
	};
};
