/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($state, $stateParams, navigation) {
	'use strict';

	var parentLink = function (stateName) {
		var stateData = navigation.getStateDataByName(stateName);
		stateData = angular.extend(
			{electionEventId: $stateParams.electionEventId},
			stateData,
		);
		var listHref = $state.href(stateName, stateData);

		return listHref;
	};

	return {
		parentLink: parentLink,
	};
};
