/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($urlRouterProvider, $stateProvider) {
	'use strict';

	// search params need to be specified for each state/route, or
	// else ui-router will ignore them. following params are universal
	// for all views.
	//
	// - search: basic search criteria (on alias/title)
	// - sortc/sortd: sort column and direction
	// - pagesize: datatable rows per page
	// - page: datatable current page
	// - select: enables selection mode for entity x
	// - status: status column filter (all entities have 'status')
	//
	// for most basic views this will be enough:
	//      url: '/election-event-list' + commonSearchQueryString
	//
	// however, any view requiring additional params (specific
	// datatable filters for instance), should append them to the url.
	//
	// also "reloadOnSearch: false" is needed on all list views.

	var commonSearchQueryString =
		'?search&sortc&sortd&pagesize&page&select&status';

	// fallback route

	$urlRouterProvider.otherwise(function ($injector) {
		var $state = $injector.get('$state');
		$state.go('login');
	});

	// asbtract root state

	$stateProvider
		.state('body', {
			abstract: true,
			templateUrl: 'app/templates/scaffolding.html',
			controller: require('./templates/scaffolding'),

			// wait for dynamically loaded i18n.json config
			resolve: {
				discard: function ($injector) {
					return $injector.get('i18nService').loadI18n();
				},
			},
		})
		.state('error', {
			abstract: true,
			templateUrl: 'app/error/error.html',
		})

		// Public states

		.state('public', {
			parent: 'body',
			abstract: true,
		})

		// Needs to change password state

		.state('change-password', {
			parent: 'body',
			abstract: true,
		})

		// Authorized states

		.state('private', {
			parent: 'body',
			abstract: true,
		})

		// Login ====================================================================

		.state('login', {
			parent: 'public',
			url: '/login',
			views: {
				'view@body': {
					templateUrl: 'app/login/login.html',
					controller: require('./login/login'),
				},
			},
			params: {
				logout: false,
			},
			data: {
				auth: false,
			},
		})

		// User account =============================================================

		.state('users-list', {
			parent: 'private',
			url: '/users-list',
			views: {
				'view@body': {
					templateUrl: 'app/user-administration/list.html',
					controller: require('./user-administration/list'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN'],
			},
		})
		.state('user-edit', {
			parent: 'private',
			url: '/users/edit/:user',
			views: {
				'view@body': {
					templateUrl: 'app/user-administration/edit.html',
					controller: require('./user-administration/edit'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN'],
			},
		})
		.state('user-new', {
			parent: 'private',
			url: '/users/new',
			views: {
				'view@body': {
					templateUrl: 'app/user-administration/edit.html',
					controller: require('./user-administration/edit'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN'],
			},
		})

		// Users administration =====================================================

		.state('user-account', {
			parent: 'private',
			url: '/user-account',
			views: {
				'view@body': {
					templateUrl: 'app/user-account/user-account.html',
					controller: require('./user-account/user-account'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER', 'BLOCKER'],
			},
		})

		// User new password ========================================================

		.state('new-password', {
			parent: 'private',
			url: '/new-password',
			views: {
				'view@body': {
					templateUrl: 'app/new-password/new-password.html',
					controller: require('./new-password/new-password'),
				},
			},
			data: {
				auth: true,
				roles: ['PREACTIVE'],
			},
			params: {
				user: null,
				currentPassword: null,
			},
		})

		// Election Events ==========================================================

		.state('election-event-list', {
			parent: 'private',
			url: '/election-events' + commonSearchQueryString,
			reloadOnSearch: false,
			views: {
				'view@body': {
					templateUrl: 'app/config-election/election-event/list.html',
					controller: require('./config-election/election-event/list'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER', 'BLOCKER'],
			},
		})
		.state('election-event-edit', {
			parent: 'private',
			url: '/election-event/edit/:electionEventId',
			views: {
				'view@body': {
					templateUrl: 'app/config-election/election-event/edit.html',
					controller: require('./config-election/election-event/edit'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
				discard: true,
			},
		})
		.state('election-event-new', {
			parent: 'private',
			url: '/election-event/new',
			views: {
				'view@body': {
					templateUrl: 'app/config-election/election-event/edit.html',
					controller: require('./config-election/election-event/edit'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
			},
		})
		.state('election-event-dashboard', {
			parent: 'private',
			url: '/election-event/:electionEventId',
			views: {
				'view@body': {
					templateUrl: 'app/config-election/election-event/dashboard.html',
					controller: require('./config-election/election-event/dashboard'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER', 'BLOCKER'],
			},
		})

		// Ballots ==================================================================

		.state('ballot-list', {
			parent: 'private',
			url: '/election-event/:electionEventId/ballots' + commonSearchQueryString,
			reloadOnSearch: false,
			views: {
				'view@body': {
					templateUrl: 'app/config-election/ballot/list.html',
					controller: require('./config-election/ballot/list'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
			},
		})
		.state('ballot-edit', {
			parent: 'private',
			url: '/election-event/:electionEventId/ballot/:ballot',
			views: {
				'view@body': {
					templateUrl: 'app/config-election/ballot/edit.html',
					controller: require('./config-election/ballot/edit'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
				discard: true,
			},
		})

		// Contests ============================================================

		.state('contest-list', {
			parent: 'private',
			url:
				'/election-event/:electionEventId/contests' + commonSearchQueryString,
			reloadOnSearch: false,
			views: {
				'view@body': {
					templateUrl: 'app/config-election/contest/list.html',
					controller: require('./config-election/contest/list'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
			},
		})

		.state('contest-edit', {
			parent: 'private',
			url: '/election-event/:electionEventId/contests/:contestType/:contest',
			views: {
				'view@body': {
					templateUrl: 'app/config-election/contest/edit.html',
					controller: require('./config-election/contest/contest-base.ctrl'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
				discard: true,
			},
		})

		// Ballot Boxes ==================================================================

		.state('ballot-box-list', {
			parent: 'private',
			reloadOnSearch: false,
			url:
				'/election-event/:electionEventId/ballot-boxes' +
				commonSearchQueryString,
			views: {
				'view@body': {
					templateUrl: 'app/config-election/ballot-box/list.html',
					controller: require('./config-election/ballot-box/list.js'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
			},
		})
		.state('ballot-box-edit', {
			parent: 'private',
			url: '/election-event/:electionEventId/ballot-box/:ballotBox',
			views: {
				'view@body': {
					templateUrl: 'app/config-election/ballot-box/edit.html',
					controller: require('./config-election/ballot-box/edit.js'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
				discard: true,
			},
		})

		// Voting Card Sets ==================================================================

		.state('voting-card-set-list', {
			parent: 'private',
			reloadOnSearch: false,
			url:
				'/election-event/:electionEventId/voting-card-sets' +
				commonSearchQueryString,
			views: {
				'view@body': {
					templateUrl: 'app/config-election/voting-card-set/list.html',
					controller: require('./config-election/voting-card-set/list.js'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
			},
		})
		.state('voting-card-set-edit', {
			parent: 'private',
			url: '/election-event/:electionEventId/voting-card-set/:votingCardSet',
			views: {
				'view@body': {
					templateUrl: 'app/config-election/voting-card-set/edit.html',
					controller: require('./config-election/voting-card-set/edit.js'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
				discard: true,
			},
		})

		// Electoral Authority ==================================================================

		.state('electoral-authority-list', {
			parent: 'private',
			reloadOnSearch: false,
			url:
				'/election-event/:electionEventId/electoral-authority' +
				commonSearchQueryString,
			views: {
				'view@body': {
					templateUrl: 'app/config-election/electoral-authority/list.html',
					controller: require('./config-election/electoral-authority/list.js'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
			},
		})
		.state('electoral-authority-edit', {
			parent: 'private',
			url:
				'/election-event/:electionEventId/electoral-authority/:electoralAuthority',
			views: {
				'view@body': {
					templateUrl: 'app/config-election/electoral-authority/edit.html',
					controller: require('./config-election/electoral-authority/edit.js'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
				discard: true,
			},
		})

		// Administration Board ==================================================================

		.state('admin-authority-list', {
			parent: 'private',
			reloadOnSearch: false,
			url: '/admin-authority' + commonSearchQueryString,
			views: {
				'view@body': {
					templateUrl: 'app/config-election/admin-authority/list.html',
					controller: require('./config-election/admin-authority/list.js'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
			},
		})
		.state('admin-authority-edit', {
			parent: 'private',
			url: '/admin-authority/:adminAuthority',
			views: {
				'view@body': {
					templateUrl: 'app/config-election/admin-authority/edit.html',
					controller: require('./config-election/admin-authority/edit.js'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
				discard: true,
			},
		})

		// Voting Cards ==================================================================

		.state('voting-card-list', {
			parent: 'private',
			reloadOnSearch: false,
			url:
				'/election-event/:electionEventId/voting-cards' +
				commonSearchQueryString,
			views: {
				'view@body': {
					templateUrl: 'app/config-election/voting-card/list.html',
					controller: require('./config-election/voting-card/list.js'),
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER', 'BLOCKER'],
			},
		})

		// 403 error ==================================================================

		.state('error-403', {
			parent: 'error',
			url: '/error/403',
			views: {
				'view@error': {
					templateUrl: 'app/error/403.html',
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER', 'BLOCKER'],
			},
		})

		// 404 error ==================================================================

		.state('error-404', {
			parent: 'error',
			url: '/error/404',
			views: {
				'view@error': {
					templateUrl: 'app/error/404.html',
				},
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER', 'BLOCKER'],
			},
		})

		// Import ===================================================================

		.state('import', {
			parent: 'private',
			url: '/import' + commonSearchQueryString,
			views: {
				'view@body': {
					templateUrl: 'app/config-election/import/import.html',
					controller: require('./config-election/import/import.js'),
				},
			},
			params: {
				sortc: 'modificationDate',
				sortd: 'DESC',
			},
			data: {
				auth: true,
				roles: ['ADMIN', 'ELECTORALOFFICER'],
			},
		});
};
