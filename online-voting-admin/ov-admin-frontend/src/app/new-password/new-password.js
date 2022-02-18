/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* global require */

module.exports = function (
	$scope,
	$stateParams,
	$state,
	Profile,
	gettext,
	toast,
	session,
	md5,
	authenticationService,
) {
	'use strict';

	$scope.minlength = 10;

	function htmlTagsError(errorsArray) {
		return _.findIndex(errorsArray, function (item) {
			return _.includes(item.code, 'htmlTags');
		});
	}

	var getError = function (input) {
		return electionEventErrors[input] ? electionEventErrors[input] : null;
	};

	$scope.setNewPassword = function () {
		if (!$scope.newPassForm.$valid) return;
		if (!validatePassword()) return;

		Profile.update(
			{},
			{
				currentPassword: $stateParams.currentPassword,
				newPassword: $scope.pass.newPassword,
				confirmNewPassword: $scope.pass.repeatPassword,
			},
			handleSuccess,
			handleError,
		);
	};

	function handleSuccess() {
		toast.show(gettext('Password changed.'), 'top left');

		authenticationService
			.login($stateParams.user, md5.createHash($scope.pass.newPassword))
			.then(function (authdata) {
				session.authenticate(authdata.data.token);
				session.setUser(authdata.data);
				$state.go('election-event-list');
			});
	}

	function handleError(err) {
		if (err.data.errors) {
			angular.forEach(err.data.errors, function (value) {
				if (htmlTagsError(err.data.errors) >= 0) {
					toast.show(gettext('No HTML tags allowed.'));
				} else {
					toast.show(
						getError(value.code) ? getError(value.code) : getError('default'),
					);
				}
			});
		} else {
			toast.show(gettext('Error saving user password.'));
		}
		$scope.isLoading = false;
	}

	function validatePassword() {
		var repeatedConsecutiveCharsRegex = /(.)\1+/;
		var atLeastOneLetterRegex = /[a-z]+/i;
		var atLeastOneDigitRegex = /[0-9]+/;
		var atLeastOneSpecialCharRegex = /[!~<>,;:_=?*+#."&§%°()\|\[\]\-\$\^\@\/]+/;

		if ($scope.pass.newPassword !== $scope.pass.repeatPassword) {
			toast.show(gettext('Passwords do not match.'), 'top left');
			return false;
		}

		if ($scope.pass.newPassword == $stateParams.currentPassword) {
			toast.show(
				gettext('Password must be different from the current one'),
				'top left',
			);
			return false;
		}

		if ($scope.pass.newPassword.length < 10) {
			toast.show(gettext('Please choose a longer password'), 'top left');
			return false;
		}

		if (!atLeastOneLetterRegex.test($scope.pass.newPassword)) {
			toast.show(
				gettext('Password must contain at least one letter.'),
				'top left',
			);
			return false;
		}

		if (!atLeastOneDigitRegex.test($scope.pass.newPassword)) {
			toast.show(
				gettext('Password must contain at least one digit.'),
				'top left',
			);
			return false;
		}

		if (!atLeastOneSpecialCharRegex.test($scope.pass.newPassword)) {
			toast.show(
				gettext('Password must contain at least one special character.'),
				'top left',
			);
			return false;
		}

		if (repeatedConsecutiveCharsRegex.test($scope.pass.newPassword)) {
			toast.show(
				gettext('Password must not contain more than two characters in a row.'),
				'top left',
			);
			return false;
		}

		return true;
	}
};
