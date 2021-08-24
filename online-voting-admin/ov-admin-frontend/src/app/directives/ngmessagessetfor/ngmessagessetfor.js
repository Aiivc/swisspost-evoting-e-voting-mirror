/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	var controller = function ($attrs) {
		$attrs['for'] = this.ngMessagesSetFor;
	};

	controller.$inject = ['$attrs'];

	return {
		bindToController: {
			ngMessagesSetFor: '@',
		},
		controller: controller,
		controllerAs: 'ngMessageSetForController',
		scope: {},
	};
};
