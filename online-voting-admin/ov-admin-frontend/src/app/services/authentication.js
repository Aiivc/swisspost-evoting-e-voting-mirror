/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = /*@ngInject*/ function ($http, $q) {
	'use strict';

	var login = function (username, password) {
		return $http.post('/ov-configuration/login', {
			username: username,
			password: password,
		});
	};

	var logout = function () {
		return $http.get('/ov-configuration/logout');
	};

	var isLoggedIn = function () {
		var deferred = $q.defer();

		$http.get('/ov-configuration/profile').then(
			function (data) {
				deferred.resolve(data);
			},
			function (msg, error) {
				deferred.reject({
					msg: msg,
					error: error,
				});
			},
		);

		return deferred.promise;
	};

	var isAuthenticated = function (auth, authenticated) {
		return authenticated ? auth : !auth;
	};

	return {
		login: login,
		logout: logout,
		isLoggedIn: isLoggedIn,
		isAuthenticated: isAuthenticated,
	};
};
