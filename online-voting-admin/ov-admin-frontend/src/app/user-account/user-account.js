/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* global require */

module.exports = function (
	$scope,
	$rootScope,
	$timeout,
	gettext,
	toast,
	Profile,
) {
	'use strict';

	var _ = require('lodash');
	var errors = {
		'user.currentPassword.invalid': gettext('Current password is invalid.'),
		'user.confirm.new.password.not.match.repeated': gettext(
			'New password and Confirm new password do not match.',
		),
		'user.new.password.not.permitted.characters': gettext(
			'The New password contains invalid characters.',
		),
		'user.current.password.null.or.empty': gettext(
			'The Current password is empty.',
		),
		'user.new.password.null.or.empty': gettext('The New password is empty.'),
		'user.confirm.new.password.null.or.empty': gettext(
			'The Confirm new password is empty',
		),
		'user.new.password.requirements.not.covered': gettext(
			'The New password requirements are not met.',
		),
	};

	$scope.isLoading = false;
	$scope.passwordPattern = '^(?=.*\\d)(?=.*[A-Za-z])([A-Za-z\\d!@#$%^&]+)$';
	$scope.profile = {};

	Profile.get(
		function (data) {
			$scope.profile.username = data.username;
			$scope.profile.name = [data.firstName, data.lastName].join(' ');
		},
		function (err) {
			console.error('Error getting the user profile: ', err);
		},
	);

	$scope.passwordFieldsRequired = function () {
		return (
			$scope.profile.currentPassword ||
			$scope.profile.newPassword ||
			$scope.profile.confirmNewPassword
		);
	};

	$scope.save = function () {
		if ($scope.aform.$dirty && $scope.passwordFieldsRequired()) {
			_.forEach($scope.aform.$error.required, function (field) {
				field.$setDirty();
				field.$setTouched();
			});
			if ($scope.aform.$valid) {
				$scope.isLoading = true;
				var profileRequest = {
					currentPassword: $scope.profile.currentPassword,
					newPassword: $scope.profile.newPassword,
					confirmNewPassword: $scope.profile.confirmNewPassword,
				};
				Profile.update(
					profileRequest,
					function (data) {
						$scope.isLoading = false;
						$scope.profile.currentPassword = $scope.profile.newPassword = $scope.profile.confirmNewPassword =
							'';
						$scope.aform.$setPristine();
						$scope.aform.$setUntouched();
						toast.show(gettext('User profile updated successfully.'));
					},
					function (err) {
						$scope.isLoading = false;
						if (err.data.errors && err.data.errors.length > 0) {
							if (
								_.find(err.data.errors, {
									code: 'user.currentPassword.invalid',
								})
							) {
								$scope.profile.currentPassword = null;
								$scope.aform.currentPassword.$setValidity(
									'incorrect-password',
									false,
								);
								$timeout(function () {
									$rootScope.$broadcast('errorFound');
								}, 100);
							}
							toast.show(gettext('Error updating user profile.'));
						}
					},
				);
			} else {
				$rootScope.$broadcast('errorFound');
			}
		} else {
			toast.show(gettext('User profile updated successfully.'));
		}
	};
};
