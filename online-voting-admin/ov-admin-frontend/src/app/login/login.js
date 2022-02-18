/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* global require */

module.exports = function (
	$scope,
	$state,
	$stateParams,
	toast,
	authenticationService,
	session,
	md5,
	gettext,
) {
	'use strict';

	$scope.errors = {};
	$scope.ident = {
		user: '',
		pass: '',
	};
	$stateParams.logout = false;

	$scope.login = function () {
		$scope.errors = {};
		$scope.loginForm.user.$setValidity('badcredentials', true);
		$scope.loginForm.pass.$setValidity('badcredentials', true);
		$scope.loginForm.$setDirty();
		$scope.loginForm.user.$setDirty();
		$scope.loginForm.pass.$setDirty();
		$scope.loginForm.user.$touched = true;
		$scope.loginForm.pass.$touched = true;
		$scope.loginForm.user.$setDirty();
		if ($scope.ident.user) {
			$scope.loginForm.user.$setValidity(
				'required',
				$scope.ident.user.trim().length > 0,
			);
		}
		if ($scope.ident.pass) {
			$scope.loginForm.pass.$setValidity(
				'required',
				$scope.ident.pass.trim().length > 0,
			);
		}

		if ($scope.loginForm.$valid) {
			authenticationService
				.login($scope.ident.user, md5.createHash($scope.ident.pass))
				.then(
					function (authdata) {
						if (authdata.data.role == 'PREACTIVE') {
							session.authenticate(authdata.data.token);
							session.setUser(authdata.data);
							$state.go('new-password', {
								user: $scope.ident.user,
								currentPassword: $scope.ident.pass,
							});
						} else {
							session.authenticate(authdata.data.token);
							session.setUser(authdata.data);
							$state.go('election-event-list');
						}
						toast.cancel();
					},
					function () {
						$scope.ident.pass = '';
						$scope.errors.messages = ['Invalid credentials'];
						$scope.loginForm.user.$setValidity('badcredentials', false);
						$scope.loginForm.pass.$setValidity('badcredentials', false);
						toast.show(
							gettext('Username or password is not correct'),
							'top left',
						);
					},
				);
		}
	};
};
