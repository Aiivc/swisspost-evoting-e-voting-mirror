/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (contestConstants) {
	'use strict';

	var contestTypes = {
		OPTIONS: {
			text: 'Options',
			link: contestConstants.OPTIONS,
		},
		LISTANDCANDIDATES: {
			text: 'List and Candidates',
			link: contestConstants.LC,
		},
	};

	return function (input, replace) {
		if (replace) {
			return contestTypes[input].link;
		} else {
			return contestTypes[input].text;
		}
	};
};
