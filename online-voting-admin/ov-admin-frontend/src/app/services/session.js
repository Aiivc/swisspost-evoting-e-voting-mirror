/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($rootScope, $window) {
	'use strict';
	this.userJWTToken = null;
	this.authenticated = false;

	var user = {};

	var authenticate = function (userJWTToken) {
		this.authenticated = true;
		this.userJWTToken = userJWTToken;
	};

	var invalidate = function () {
		this.userJWTToken = null;
		this.authenticated = false;
	};

	var setUser = function (data) {
		angular.copy(data, user);
	};

	var getUser = function () {
		return user;
	};

	var logout = function () {
		$rootScope.$emit('logout');
	};

	return {
		authenticate: authenticate,
		invalidate: invalidate,
		setUser: setUser,
		getUser: getUser,
		user: user,
		logout: logout,
	};
};
