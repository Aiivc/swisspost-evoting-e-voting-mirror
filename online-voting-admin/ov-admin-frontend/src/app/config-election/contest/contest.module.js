/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = angular
	.module('app.contests', ['gettext', 'ui.router'])

	.controller('ContestBaseController', require('./contest-base.ctrl'))
	.controller(
		'ContestOptionsController',
		require('./components/contest-options.ctrl'),
	)
	.controller(
		'ContestListandcandidatesController',
		require('./components/contest-listandcandidates.ctrl'),
	)

	.directive('contestOptions', require('./components/contest-options'))
	.directive(
		'contestListandcandidates',
		require('./components/contest-listandcandidates'),
	)
	.directive('contestConfig', require('./components/contest-config'))
	.directive('contestCommon', require('./components/contest-common'))
	.directive('input', require('./components/input'))
	.directive('configInput', require('./components/config-input'))

	.factory('contestConstants', require('./components/contest-constants')).name;
