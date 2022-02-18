/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
angular.module('app.service.session', []).service('session', function () {
	'use strict';

	this.userJWTToken = null;

	this.authenticate = function (userJWTToken) {
		this.authenticated = true;
		this.userJWTToken = userJWTToken;
	};

	this.authenticated = false;
});
