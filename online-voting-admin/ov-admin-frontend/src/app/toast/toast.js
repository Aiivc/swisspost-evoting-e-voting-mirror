/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = /*@ngInject*/ function ($mdToast, gettextCatalog) {
	'use strict';

	var show = function (message, position) {
		$mdToast.show(
			$mdToast
				.simple()
				.parent(angular.element(document.body))
				.content(gettextCatalog.getString(message))
				.position(!position ? 'bottom right' : position)
				.hideDelay(3000),
		);
	};

	var simple = function (message, action, position) {
		var toast = $mdToast
			.simple()
			.parent(angular.element(document.body))
			.content(gettextCatalog.getString(message))
			.action(gettextCatalog.getString(action))
			.position(!position ? 'bottom right' : position)
			.hideDelay(0);
		$mdToast.show(toast);
	};

	var cancel = function () {
		$mdToast.cancel();
	};

	var hide = function () {
		$mdToast.hide();
	};

	return {
		show: show,
		simple: simple,
		cancel: cancel,
		hide: hide,
	};
};
