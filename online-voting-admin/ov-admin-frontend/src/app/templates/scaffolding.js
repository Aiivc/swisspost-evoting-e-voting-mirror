/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($state, $rootScope, $scope) {
	'use strict';

	$scope.isUserLogged = function (state) {
		return state.parent === 'private';
	};

	$scope.isPasswordChange = function (state) {
		return state.name === 'new-password';
	};

	$scope.userLogged = $scope.isUserLogged($state.current);
	$scope.passwordChange = $scope.isPasswordChange($state.current);

	$rootScope.$on('$stateChangeSuccess', function (event) {
		$scope.userLogged = $scope.isUserLogged($state.current);
		$scope.passwordChange = $scope.isPasswordChange($state.current);
	});
};
