/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($state, $mdSidenav, navigation, i18nService) {
	'use strict';

	return {
		require: 'ngModel',
		scope: {
			otherModel: '=compareTo',
		},
		link: function (scope, element, attributes, modelVal) {
			modelVal.$validators.compareTo = function (val) {
				if (val) {
					return val === scope.otherModel;
				} else {
					return true;
				}
			};
			scope.$watch('otherModel', function () {
				modelVal.$validate();
			});
		},
	};
};
