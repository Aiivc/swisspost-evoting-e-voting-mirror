/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
/* global require */

var _ = require('lodash');

var contestModule = require('./config-election/contest/contest.module');

require('./datatable/datatable');

angular.module('app.services', []).factory({
	// services
	authenticationService: require('./services/authentication'),
	electionEventService: require('./services/electionevent'),
	ballotBoxService: require('./services/ballotbox'),
	votingCardSetService: require('./services/votingcardset'),
	electoralAuthorityService: require('./services/electoralauthority'),
	ballotService: require('./services/ballot'),
	contestService: require('./services/contest'),
	adminAuthorityService: require('./services/adminauthority'),
	votingCardService: require('./services/votingcard'),
	i18nService: require('./services/i18n'),
	translationService: require('./services/translation'),
	importService: require('./services/import'),
	userService: require('./services/user'),
	entityLockService: require('./services/entity-lock'),
	session: require('./services/session'),
	navigation: require('./services/navigation/navigation'),
	breadcrumb: require('./services/breadcrumb'),
	Resources: require('./services/resources'),
	helpers: require('./services/helpers'),
	entityType: require('./services/entitytype'),
	activeFilters: require('./services/active-filters'),
	configElectionConstants: require('./config-election/config-election-constants'),
	// ui
	toast: require('./toast/toast'),
	modal: require('./modal/modal'),
	// resources
	ElectionEvent: require('./resources/electionevent'),
	Ballot: require('./resources/ballot'),
	BallotBox: require('./resources/ballotbox'),
	Contest: require('./resources/contest'),
	VotingCard: require('./resources/votingcard'),
	VotingCardSet: require('./resources/votingcardset'),
	ElectoralAuthority: require('./resources/electoralauthority'),
	AdminAuthority: require('./resources/adminauthority'),
	SystemInfo: require('./resources/systeminfo'),
	Import: require('./resources/import'),
	Profile: require('./resources/profile'),
	User: require('./resources/user'),
	// interceptors
	HttpErrorHandler: require('./services/interceptors'),
	LanguageInjector: require('./services/language-injector'),
});

angular.module('app.directives', []).directive({
	svSidebar: require('./directives/sv-sidebar/sv-sidebar'),
	tabBar: require('./directives/tabbar/tabbar'),

	ovToolbar: require('./directives/toolbar/toolbar'),
	ovActionbar: require('./directives/actionbar/actionbar'),
	ovActionbarTop: require('./directives/actionbar/actionbartop'),
	ovErrorFocus: require('./directives/errorfocus/errorfocus'),
	ovFieldName: require('./directives/fieldname/fieldname'),
	ovSticky: require('./directives/sticky/sticky'),

	ovListView: require('./directives/listview/listview'),
	ovListViewFilter: require('./directives/listview/listviewfilter'),
	ovListViewItem: require('./directives/listview/listviewitem'),
	tableWrapper: require('./directives/listview/listviewHeadShadow'),

	ngMessagesSetFor: require('./directives/ngmessagessetfor/ngmessagessetfor'),

	autoFocus: require('./directives/autofocus/autofocus'),
	discardChanges: require('./directives/discardchanges/discardchanges'),
	ovDate: require('./directives/date/date'),
	ovTime: require('./directives/time/time'),
	ovValidNumber: require('./directives/validnumber/validnumber'),
	ovEnter: require('./directives/enter/enter'),
	noDirty: require('./directives/nodirty/nodirty'),
	seatsCandidates: require('./directives/seatscandidates/seatscandidates'),
	download: require('./directives/download/download'),
	timezones: require('./directives/timezones/timezones'),
	localTime: require('./directives/localtime/localtime'),
	compareTo: require('./directives/compareto/compareto'),
	incorrectPass: require('./directives/incorrectpass/incorrectpass'),
	emptyList: require('./directives/empty-list/empty-list'),
});

angular
	.module('app', [
		'angular-jwt',
		'angular-md5',
		'datatable',
		'ngResource',
		'ngMaterial',
		'ngMessages',
		'ngSanitize',
		'ngFileUpload',
		'ui.router',
		'nvd3',
		'gettext',
		'app.templates',
		'app.services',
		'app.directives',
		contestModule,
	])

	.filter({
		contestType: require('./filters/contesttype'),
		vcStatus: require('./filters/votingcardstatus'),
		importStatus: require('./filters/importstatus'),
		balloBoxTest: require('./filters/ballotboxtestflag'),
		contestLanguageName: require('./filters/contestlanguagename'),
	})

	.config(require('./routes.js'))
	.run(require('./run.js'))

	// drop theming feature from Angular Material
	.config(function ($provide) {
		'use strict';
		$provide.constant('$MD_THEME_CSS', '');
	})

	.config(function ($httpProvider, jwtInterceptorProvider) {
		'use strict';

		// Configure the authHeader name for jwt token

		jwtInterceptorProvider.authHeader = 'X-CSRF-TOKEN';
		jwtInterceptorProvider.authPrefix = '';
		jwtInterceptorProvider.tokenGetter = /*@ngInject*/ function (session) {
			return session.userJWTToken;
		};
		$httpProvider.interceptors.push('jwtInterceptor');
		$httpProvider.interceptors.push('HttpErrorHandler');
		$httpProvider.interceptors.push('LanguageInjector');

		$httpProvider.defaults.headers.delete = {
			'Content-Type': 'application/json;charset=utf-8',
		};
	})

	.run(function (
		$rootScope,
		$window,
		$state,
		SystemInfo,
		session,
		navigation,
		gettext,
		i18nService,
	) {
		'use strict';

		SystemInfo.get().$promise.then(
			function (data) {
				$rootScope.systemVersion = data.systemVersion;
			},
			function (err) {
				console.error('Error getting the system version: ', err);
			},
		);

		// safe apply
		$rootScope.safeApply = function (fn) {
			var phase = this.$root.$$phase;
			if (phase === '$apply' || phase === '$digest') {
				if (fn && typeof fn === 'function') {
					fn();
				}
			} else {
				this.$apply(fn);
			}
		};

		$rootScope.isAuthorized = function (authorizedRoles) {
			if (!angular.isArray(authorizedRoles)) {
				authorizedRoles = [authorizedRoles];
			}
			return authorizedRoles.indexOf(session.user.role) !== -1;
		};

		$rootScope.$on('$stateChangeSuccess', function (
			event,
			toState,
			toParams,
			fromState,
		) {
			var skipCurrent = false;

			if (toState && toState.name && !toParams.logout) {
				if (toState.name === fromState.name || toParams.skip) {
					skipCurrent = true;
				}
				navigation.saveStateData(
					navigation.filterSearchParams(toState.url, toParams),
					skipCurrent,
				);
			}
		});

		$rootScope.getLangAttr = function () {
			try {
				return i18nService.transformLanguageCode(
					i18nService.getCurrentLanguage().code,
					true,
				);
			} catch (e) {
				return '';
			}
		};

		$rootScope.$on('logout', function () {
			$state.transitionTo('login', {
				electionEventId: null,
				logout: true,
				skip: true,
			});
		});

		i18nService.getContestLanguages().then(
			function (data) {
				i18nService.mapContestLanguages(data);
			},
			function (err) {
				console.error('Error getting contest languages: ', err);
				throw e;
			},
		);

		// literal for translation
		gettext('New');
		gettext('Completed');
		gettext('Uploaded at');
		gettext('listsAndCandidates');
		gettext('options');
	});
