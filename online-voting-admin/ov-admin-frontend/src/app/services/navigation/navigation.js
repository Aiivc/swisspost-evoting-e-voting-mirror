/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
// handles navigation and state across views, synching with $location
// service

module.exports = /*@ngInject*/ function ($state, $location) {
	'use strict';

	var _ = require('lodash');

	var states = [];
	var settings = [];

	var getCurrentState = function (skipCurrent) {
		var lastState = {};
		if (!skipCurrent) {
			lastState = _.last(states);
		}
		if (lastState && lastState.name === $state.current.name) {
			return lastState;
		} else {
			var newState = {
				name: $state.current.name,
				url: $state.current.url,
				data: {},
			};
			states.push(newState);
			return newState;
		}
	};

	// filter out params not desired in url search fragment

	var filterSearchParams = function (url, params) {
		var parmIds = _.last(url.split(/(:|\/)/));
		var filteredParms = {};
		_.each(params, function (v, i) {
			if (parmIds.indexOf(i) > 0) {
				filteredParms[i] = v;
			}
		});
		return filteredParms;
	};

	// save state data for current state
	// note that new info is merged, not replaced

	var saveStateData = function (stateData, skipCurrent) {
		var currentState = getCurrentState(skipCurrent);

		_.merge(currentState.data, stateData, function (obj, src) {
			if (!src) {
				return obj;
			} else {
				return undefined;
			}
		});

		settings[currentState.name] = currentState.data;

		$location.search(filterSearchParams(currentState.url, currentState.data));
	};

	// get state data for current state

	var getStateData = function () {
		return getCurrentState().data;
	};

	// get stata for a specific state

	var getStateDataByName = function (stateName) {
		return settings[stateName];
	};

	// go to a state, with initial parameters. optionally, drop the current state

	var goTo = function (stateName, stateData, drop) {
		var newState = {
			name: stateName,
			url: $state.get(stateName).url,
			data: stateData,
		};

		if (drop) {
			states.splice(-1, 1);
		}

		states.push(newState);
		$state.go(stateName, stateData);
	};

	// go back

	var goBack = function (defaultState, defaultData) {
		// discard current state (we ain't going to look back!)
		if (states.length > 1) {
			states.length--;
		}

		// now go to current last state, if available
		var previousState = _.last(states);
		if (previousState && previousState.name !== $state.current.name) {
			if (defaultData && previousState.data !== defaultData) {
				$state.go(previousState.name, defaultData);
			} else {
				$state.go(previousState.name, previousState.data);
			}
		} else if (defaultState) {
			$state.go(defaultState, defaultData);
		}
	};

	return {
		filterSearchParams: filterSearchParams,
		saveStateData: saveStateData,
		getStateData: getStateData,
		getStateDataByName: getStateDataByName,
		goTo: goTo,
		goBack: goBack,
	};
};
