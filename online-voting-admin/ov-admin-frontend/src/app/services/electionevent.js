/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function ($http, ElectionEvent, AdminAuthority) {
	'use strict';

	var electionEvent = {
		id: null,
		title: null,
		counters: null,
	};

	var setElectionEvent = function (newEvent, oldEvent) {
		if (!newEvent) {
			electionEvent.id = null;
			electionEvent.title = null;
			electionEvent.counters = null;
		} else {
			if (newEvent && newEvent !== oldEvent) {
				ElectionEvent.getCounters({id: newEvent}, function (data) {
					if (data) {
						electionEvent.id = data.id;
						electionEvent.title = data.title;
						electionEvent.counters = data.counters;
					}
				});
			} else {
				updateCounters();
			}
		}
	};

	var setElectionEventTitle = function (title) {
		if (title) {
			electionEvent.title = title;
		}
	};

	var getElectionEvent = function () {
		return electionEvent;
	};

	var updateCounters = function () {
		if (electionEvent.id) {
			ElectionEvent.getCounters({id: electionEvent.id}, function (data) {
				if (data) {
					electionEvent.counters = data.counters;
				}
			});
		}
	};

	var resetCurrentElectionEvent = function () {
		electionEvent = {
			id: null,
			title: null,
			counters: null,
		};
	};

	var remove = function (idsToRemove, ignoreLocked) {
		return $http({
			url: '/ov-configuration/api/election_events',
			method: 'DELETE',
			ignoreCounters: true,
			data: {
				idsToRemove: idsToRemove,
				ignoreLocked: ignoreLocked,
			},
		});
	};

	return {
		setElectionEvent: setElectionEvent,
		setElectionEventTitle: setElectionEventTitle,
		getElectionEvent: getElectionEvent,
		updateCounters: updateCounters,
		remove: remove,
		electionEventResource: ElectionEvent,
		electionEvent: electionEvent,
		AdminAuthorityResource: AdminAuthority,
		resetCurrentElectionEvent: resetCurrentElectionEvent,
	};
};
