/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function ($resource, $httpParamSerializer) {
	'use strict';
	return $resource(
		'/ov-configuration/api/election_events/:electionEventId/voting_cards/:key/:value',
		{},
		{
			search: {
				method: 'GET',
				url:
					'/ov-configuration/api/election_events/:electionEventId/voting_cards/query',
				paramSerializer: function (params) {
					if (params.search) {
						params.id = encodeURIComponent(params.search);
						delete params.search;
					}
					return $httpParamSerializer(params);
				},
			},
			block: {
				method: 'PUT',
			},
			downloadInactive: {
				method: 'GET',
				responseType: 'arraybuffer',
			},
		},
	);
};
