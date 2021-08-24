/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$state,
	modal,
	toast,
	session,
	authenticationService,
	gettext,
) {
	'use strict';

	return {
		restrict: 'A',
		link: function (scope) {
			var onStateChangeOff = scope.$on('$stateChangeStart', function (
				event,
				newState,
				newParams,
			) {
				if (
					!scope.aform ||
					!scope.aform.$dirty ||
					!session.authenticated ||
					newState.name === 'error-404'
				) {
					return;
				}

				var confirm = modal.confirm(
					gettext('Discard unsaved changes?'),
					gettext(
						'You have made changes and have not saved them. Do you really want to discard them?',
					),
					event,
				);

				modal.show(confirm).then(
					function () {
						onStateChangeOff();
						if (newState.name === 'login') {
							authenticationService.logout();
							session.invalidate();
						} else if (session.authenticated) {
							toast.show(gettext('Changes discarded'));
						}
						$state.transitionTo(newState, newParams);
					},
					function () {
						// do nothing
					},
				);

				event.preventDefault();

			});
		},
	};
};
