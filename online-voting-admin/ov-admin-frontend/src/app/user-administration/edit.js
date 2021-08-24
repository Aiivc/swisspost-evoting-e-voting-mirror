/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$rootScope,
	$stateParams,
	translationService,
	userService,
	breadcrumb,
	Resources,
	navigation,
	toast,
	gettext,
	modal,
) {
	'use strict';

	$scope.title =
		translationService.gettext('Users') +
		'>' +
		($scope.creating && !$scope.data.title)
			? $scope.newUser
			: $scope.data.title;
	$scope.time = 'dd/mm/yyyy';
	$scope.creating = !$stateParams.user || $stateParams.user == 'new';
	$scope.newUser = translationService.gettext('New user');
	$scope.maxlength = {
		name: 50,
		firstName: 50,
		lastName: 50,
		email: 50,
		phoneNumber: 50,
		additionalInformation: 250,
		password: 120,
	};

	// if is new, init user to active
	if ($scope.creating) {
		$scope.data = {};
		$scope.data.enabled = true;
	}

	$scope.electionEventErrors = {
		default: gettext('There was an error saving the user.'),
		'default.update': gettext('There was an error updating the user.'),
		'role.notfound': gettext('The selected role is not available.'),
		'username.exists': gettext('This username already exists.'),
	};

	// manage custom errors
	function setCustomErrors(object, error) {
		object.$setValidity(error, false);
	}

	$scope.clearCustomErrors = function (object) {
		if ($scope.aform.$submitted) {
			angular.forEach($scope.electionEventErrors, function (value, key) {
				object.$setValidity(key, true);
			});
		}
	};

	function htmlTagsError(errorsArray) {
		return _.findIndex(errorsArray, function (item) {
			return _.includes(item.code, 'htmlTags');
		});
	}

	var getError = function (input) {
		return $scope.electionEventErrors[input]
			? $scope.electionEventErrors[input]
			: null;
	};

	$scope.save = function (event) {
		if ($scope.aform.$valid) {
			$scope.isLoading = true;

			if ($scope.creating) {
				var newUser = new Resources.User();
				newUser.username = $scope.data.username;
				newUser.firstName = $scope.data.firstName;
				newUser.lastName = $scope.data.lastName;
				newUser.email = $scope.data.email;
				newUser.phoneNumber = $scope.data.phoneNumber;
				newUser.additionalInformation = $scope.data.additionalInformation;
				newUser.enabled = $scope.data.enabled;
				newUser.password = $scope.data.password;
				newUser.role = $scope.data.role;

				newUser.$save().then(handleSaveSuccess, handleSaveError);
			} else {
				updateUser(event);
			}
		} else {
			$scope.isLoading = false;
			$rootScope.$broadcast('errorFound');
		}
	};

	$scope.delete = function (event) {
		var userId = $scope.data.id;
		var warningMessage = translationService.getString(
			translationService.gettext('Do you really want to delete this user?'),
		);
		var confirm = modal.confirm(
			translationService.gettext('Delete user'),
			warningMessage,
			event,
		);

		modal.show(confirm).then(
			function () {
				userService.remove([userId]).then(function (data) {
					navigation.goBack('users-list');
					toast.show(translationService.gettext('User deleted'));
				});
			},
			function () {
				// do nothing
			},
		);
	};

	if (!$scope.creating) {
		getUser();
	}

	function handleSaveSuccess(data) {
		$scope.aform.$setPristine();

		if ($scope.creating) {
			$scope.data.id = data.id;
			$scope.data.modificationDate = data.created;
			$stateParams.user = data.id;
			$scope.creating = false;
			toast.show(gettext('User saved.'));
		} else {
			toast.show(gettext('User updated successfully.'));
		}

		$scope.isLoading = false;
	}

	function handleSaveError(err) {
		if (err.data.errors) {
			angular.forEach(err.data.errors, function (value) {
				if (htmlTagsError(err.data.errors) >= 0) {
					toast.show(gettext('No HTML tags allowed.'));
				} else if (value.code === 'username.exists') {
					setCustomErrors($scope.aform.username, 'username.exists');
				} else {
					toast.show(
						getError(value.code) ? getError(value.code) : getError('default'),
					);
				}
			});
		} else {
			toast.show(gettext('Error saving user.'));
		}
		$scope.isLoading = false;
	}

	function updateUser(event) {
		if ($scope.data.password) {
			var warningMessage = translationService.getString(
				translationService.gettext(
					'You have edited the user password. Are you sure you want to reset the user password?',
				),
			);
			var confirm = modal.confirm(
				translationService.gettext('Reset user password?'),
				warningMessage,
				event,
			);

			modal.show(confirm).then(
				function () {
					updateUserConfirmed();
					//reset pass input field to prevent updating it again if the user changes something else in the form
					$scope.data.password = '';
				},
				function () {
					$scope.isLoading = false;
				},
			);
		} else {
			updateUserConfirmed();
		}
	}

	function updateUserConfirmed() {
		var user = new Resources.User();
		user.username = $scope.data.username;
		user.firstName = $scope.data.firstName;
		user.lastName = $scope.data.lastName;
		user.email = $scope.data.email;
		user.phoneNumber = $scope.data.phoneNumber;
		user.additionalInformation = $scope.data.additionalInformation;
		user.enabled = $scope.data.enabled;
		user.password = $scope.data.password;
		user.role = $scope.data.role;

		Resources.User.update(
			{
				key: 'id',
				value: $stateParams.user,
			},
			user,
			handleSaveSuccess,
			handleSaveError,
		);
	}

	function getUser() {
		Resources.User.get(
			{
				key: 'id',
				value: $stateParams.user,
			},
			function (data) {
				$scope.data = data.entities[0];
				$scope.aform.$setPristine();
			},
		);
	}

	$scope.list = {
		title: translationService.gettext('Users'),
		href: breadcrumb.parentLink('users-list'),
	};
};
