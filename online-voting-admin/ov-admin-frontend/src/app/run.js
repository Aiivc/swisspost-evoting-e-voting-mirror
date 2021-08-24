/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$rootScope,
	$state,
	authenticationService,
	session,
	electionEventService,
) {
	'use strict';

	$rootScope.profileChecked = false;

	$rootScope.$on('$stateChangeStart', function (
		event,
		toState,
		toParams,
		fromState,
	) {
		if (session.authenticated) {
			var isAuthenticated = authenticationService.isAuthenticated(
				toState.data.auth,
				session.authenticated,
			);
			if (!toParams.logout && (!isAuthenticated || toState.url === '/login')) {
				event.preventDefault();
			}
		} else {
			if (fromState.url === '^' && !$rootScope.profileChecked) {
				event.preventDefault();

				authenticationService.isLoggedIn().then(
					function (authdata) {
						$rootScope.profileChecked = true;

						session.authenticate(authdata.token);
						session.setUser(authdata);

						if (toState.url !== '/login') {
							$state.go(toState, toParams);
						} else {
							$state.go('election-event-list', {electionEventId: null});
						}

					},
					function () {
						event.preventDefault();
						$rootScope.profileChecked = true;
						$state.go('login');

					},
				);
			} else if (toState.data.auth) {
				$state.go('login');

			}
		}
	});

	$rootScope.$on('$stateChangeSuccess', function (
		event,
		toState,
		toParams,
		fromState,
		fromParams,
	) {
		if (
			session.authenticated &&
			toState.name === 'login' &&
			fromState.url !== '^'
		) {
			authenticationService.logout();
			session.invalidate();
		}
		electionEventService.setElectionEvent(
			toParams.electionEventId,
			fromParams.electionEventId,
		);
	});
};
