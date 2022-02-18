/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = /*@ngInject*/ function ($mdDialog, gettext, gettextCatalog) {
	'use strict';

	var confirm = function (title, message, targetEvent) {
		return $mdDialog
			.confirm()
			.parent(angular.element(document.body))
			.title(gettextCatalog.getString(title))
			.content(gettextCatalog.getString(message))
			.ariaLabel(gettextCatalog.getString(title))
			.ok(gettextCatalog.getString(gettext('OK')))
			.cancel(gettextCatalog.getString(gettext('Cancel')))
			.targetEvent(targetEvent);
	};

	var alert = function (title, message, targetEvent) {
		return $mdDialog
			.alert()
			.parent(angular.element(document.body))
			.clickOutsideToClose(true)
			.title(gettextCatalog.getString(title))
			.content(gettextCatalog.getString(message))
			.ok(gettextCatalog.getString(gettext('OK')))
			.targetEvent(targetEvent);
	};

	var custom = function (title, message, okMessage, targetEvent) {
		return $mdDialog
			.confirm()
			.parent(angular.element(document.body))
			.clickOutsideToClose(true)
			.title(gettextCatalog.getString(title))
			.content(gettextCatalog.getString(message))
			.ok(gettextCatalog.getString(okMessage))
			.cancel(gettextCatalog.getString(gettext('Cancel')))
			.targetEvent(targetEvent);
	};

	var show = function (modal) {
		return $mdDialog.show(modal);
	};

	var cancel = function () {
		return $mdDialog.cancel();
	};

	// var ok = function(payload) {
	//     return $mdDialog.ok(payload);
	// };

	var hide = function (answer) {
		return $mdDialog.hide(answer);
	};

	return {
		confirm: confirm,
		alert: alert,
		custom: custom,
		show: show,
		//ok: ok,
		cancel: cancel,
		hide: hide,
	};
};
