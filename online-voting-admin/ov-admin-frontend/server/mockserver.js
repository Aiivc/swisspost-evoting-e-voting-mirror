/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
//ems back office  mock server
//----------------------------

var express = require('express'),
	bodyParser = require('body-parser'),
	multer = require('multer'),
	upload = multer({
		dest: 'uploads/'
	}),
	app = express();

app.use(bodyParser.json());

//authentication
//--------------

app.post('/ov-configuration/login', function (req, res) {

	if (req.body.user == req.body.pass || req.body.user == 'admin') {
		res.send({
			"username": "admin",
			"firstName": "Admin",
			"token": "3845a63e4b6f4761a84bec433d2d588b",
			"role": "ADMIN",
			"permissions": [{
				"electionEvent": ["view", "edit"]
			}, {
				"contest": ["view", "edit"]
			}, {
				"ballot": ["view", "edit"]
			}]
		});
	} else {
		res.status(403).send('Forbidden!');
	}
});

//profile
//-------

app.get('/ov-configuration/profile', function (req, res) {

	var profile = {
		username: 'admin',
		firstName: 'Admin',
		lastName: 'Adminopoulos',
		token: '3845a63e4b6f4761a84bec433d2d588b',
		permissions: [{
			electionEvent: ['view', 'edit']
		}],
		role: 'ADMIN'
	};

	res.send(profile);

});

app.put('/ov-configuration/profile', function (req, res) {

	var profile = {
		username: 'admin',
		firstName: 'Admin',
		lastName: 'Adminopoulos',
		token: '3845a63e4b6f4761a84bec433d2d588b',
		permissions: [{
			electionEvent: ['view', 'edit']
		}],
		role: 'ADMIN'
	};

	res.send(profile);

	//res.status(403).send('Forbidden!');
});

// logout
//-------

app.get('/ov-configuration/logout', function (req, res) {

	res.send(200);

});

// System info (version)
//----------------------

app.get('/ov-configuration/system_info', function (req, res) {

	var info = {
		systemVersion: '2.0.3-S15-SNAPSHOT'
	};

	res.send(info);

});

//election setup / election event list
//---------------------------------------------------------

app.get('/ov-configuration/api/election_events', function (req, res) {

	var entities = require('./responses/election-events/all.json');

	// handle server side pagination, sort and filter
	var offset = parseInt(req.query.offset, 10);
	var size = parseInt(req.query.size, 10);
	var orderBy = req.query.orderFieldName;
	var orderDir = req.query.orderDirection;
	var basicSearch = req.query.basicSearch;
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}


	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};
	res.send(result);
});

//election setup / election event item
//---------------------------------------------------------

app.get('/ov-configuration/api/election_events/id/:id', function (req, res) {

	var id = req.params.id;

	var result = {
		entities: [{
			resourceId: id,
			title: "2015 Brasil ElectionEvent",
			alias: "2015BRAEE",
			status: "New",
			description: "Brasil Election Event 2015",
			modificationDate: "2014-04-13T23:45Z",
			boundAdministrationAuthority: {
				resourceId: 1,
				title: 'Administration Board 1',
				alias: '201501',
				tenant: null,
				status: "New",
				description: "",
				minimumThreshold: null,
				modificationDate: "2015-10-15T10:49Z",
				administrationBoardMembers: [{
					memberName: "BB",
					order: 0
				}, {
					memberName: "CCC",
					order: 1
				}],
				boundElectionEvents: []
			},
			dateFrom: "13/4/2015",
			timeFrom: "13:12",
			dateTo: "15/4/2015",
			timeTo: "15:20",
			timeZone: "+03:00",
			links: [{
				rel: "self",
				href: "http://localhost:8080/ov-configuration/api/election_events/id/1"
			}]
		}]
	};

	if (id == '000') {
		res.status(404).send('Not Found!');
	} else {
		res.send(result);
	}
});

//election setup / save new election event item

app.post('/ov-configuration/api/election_events', function (req, res) {

	var result = {
		id: '2'
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / update election event item

app.put('/ov-configuration/api/election_events/id/:id', function (req, res) {

	var result = {
		entities: [{
			resourceId: "222",
			title: "2015 Brasil ElectionEvent",
			alias: "2015BRAEE",
			status: "New",
			description: "Brasil Election Event 2015",
			modificationDate: "2020-04-13T23:45Z",
			boundAdministrationAuthority: {
				resourceId: 1,
				title: 'Administration Board 1',
				alias: '201501',
				tenant: null,
				status: "New",
				description: "",
				minimumThreshold: null,
				modificationDate: "2015-10-15T10:49Z",
				administrationBoardMembers: [{
					memberName: "BB",
					order: 0
				}, {
					memberName: "CCC",
					order: 1
				}],
				boundElectionEvents: []
			},
			dateFrom: "13/4/2015",
			timeFrom: "13:12",
			dateTo: "15/4/2015",
			timeTo: "15:20",
			timeZone: "+03:00",
			links: [{
				rel: "self",
				href: "http://localhost:8080/ov-configuration/api/election_events/id/1"
			}]
		}]
	};

	res.send(result);

	//res.status(403).send('Forbidden!');
});

//election setup / election even dashboard

app.get('/ov-configuration/api/election_events/:id/counters', function (req, res) {

	var id = req.params.id;

	var result = {
		id: "1",
		title: "Athens Election Event 2014",
		counters: {
			ballotsCount: 256,
			ballotBoxesCount: 346,
			votationsCount: 764,
			votingCardSetsCount: 567,
			votingCardsCount: 876,
			electionAuthoritiesCount: 568,
			reportsCount: 145
		},
		message: null,
		errors: null
	};

	res.send(result);
});

//election setup / contests

app.get('/ov-configuration/api/election_events/:id/contests', function (req, res) {

	var id = req.params.id;

	var rawEntities = require('./responses/election-events/contests.json');
	var entities = rawEntities.map(function (entity) {
		entity.electionEventId = id;
		return entity;
	});

	// handle server side pagination, sort and filter
	var offset = parseInt(req.param('offset'), 10) || 0;
	var size = parseInt(req.param('size'), 10) || 5;
	var orderBy = req.param('orderFieldName');
	var orderDir = req.param('orderDirection');
	var basicSearch = req.param('basicSearch');
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}

	var electionEventId = id;
	var electionEventTitle = "Some election event"

	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		"electionEventId": electionEventId,
		"electionEventTitle": electionEventTitle,
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};

	res.send(result);

});

//election setup / contests / get contest

app.get('/ov-configuration/api/election_events/:id/contests/:key/:value', function (req, res) {

	var contestType = req.query.contestType;

	var contest = require('./responses/election-events/' + contestType + '.json');
	res.send(contest);

});

// election setup / new contest

app.post('/ov-configuration/api/election_events/:id/contests', function (req, res) {

	var event = req.params.id;


	var result = {
		electionEventId: event,
		id: 5
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

// eletion setup / update contest
app.put('/ov-configuration/api/election_events/:event/contests/id/:id', function (req, res) {

	var result = {
		electionEventId: req.params.id,
		electionEventTitle: 'electionEventTitle',
		errors: [],
		entities: [req.body]
	};

	res.send(result);
});

app.get('/ov-configuration/api/election_events/:event/contests/:type/id/:id', function (req, res) {
	var event = req.params.event;
	var id = req.params.id;

	var result = require('./responses/election-events/anargiroi.json');
	result.entities[0].type = id == 4 ? "PROPORTIONAL_REPRESENTATION" : id == 444444 ? "PREFECT" : "VOTATION",

		res.send(result);
});

//election setup / ballot

app.get('/ov-configuration/api/election_events/:id/ballots', function (req, res) {

	var id = req.params.id;

	var rawEntities = require('./responses/election-events/ballots.json');
	var entities = rawEntities.map(function (entity) {
		entity.electionEventId = id;
		return entity;
	});

	// handle server side pagination, sort and filter
	var offset = parseInt(req.param('offset'), 10) || 0;
	var size = parseInt(req.param('size'), 10) || 5;
	var orderBy = req.param('orderFieldName');
	var orderDir = req.param('orderDirection');
	var basicSearch = req.param('basicSearch');
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}

	var electionEventId = id;
	var electionEventTitle = "Some election event"

	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		"electionEventId": electionEventId,
		"electionEventTitle": electionEventTitle,
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};

	res.send(result);

});

//election setup / new ballot

app.post('/ov-configuration/api/election_events/:id/ballots', function (req, res) {

	var event = req.params.id;


	var result = {
		electionEventId: event,
		id: 9
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / update ballot

app.put('/ov-configuration/api/election_events/:event/ballots/id/:id', function (req, res) {

	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "Ballot",
		electionEventTitle: null,
		errors: [],
		entities: [{
			resourceId: "1",
			electionEventId: "1",
			title: "Anargiroi Ballot A",
			alias: "BALL",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			modificationDate: "2012-04-23T03:00Z",
			type: "BALLOT",
			boundContests: [{
				resourceId: "1",
				electionEventId: "1",
				title: "Contest Title",
				alias: "CONT",
				status: "New",
				description: "Contest Description",
				modificationDate: "2015-06-15T13:52Z",
				type: "VOTATION",
				links: []
			}],
			boundBallotBoxes: [{
				resourceId: "246",
				electionEventId: "1",
				ballotId: "1",
				title: "Ekali Ballot Box B",
				alias: "VOTB",
				status: "New",
				description: "The Ekali for Ecological issue 2",
				dateFrom: "23/04/2012",
				timeFrom: "00:00",
				dateTo: "23/04/2013",
				timeTo: "00:00",
				modificationDate: "2012-04-23T03:00Z",
				links: []
			}],
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/election_events/1/ballots/id/1"
			}]
		}],
		links: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / get single ballot

app.get('/ov-configuration/api/election_events/:event/ballots/id/:id', function (req, res) {
	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "Ballot",
		electionEventTitle: null,
		errors: [],
		entities: [{
			resourceId: "1",
			electionEventId: "1",
			title: "Anargiroi Ballot A",
			alias: "BALL",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			modificationDate: "2012-04-23T03:00Z",
			type: "BALLOT",
			boundContests: [{
				resourceId: "1",
				electionEventId: "1",
				title: "Contest Title",
				alias: "CONT",
				status: "New",
				description: "Contest Description",
				modificationDate: "2015-06-15T13:52Z",
				type: "VOTATION",
				links: []
			}],
			boundBallotBoxes: [{
				resourceId: "246",
				electionEventId: "1",
				ballotId: "1",
				title: "Ekali Ballot Box B",
				alias: "VOTB",
				status: "New",
				description: "The Ekali for Ecological issue 2",
				dateFrom: "23/04/2012",
				timeFrom: "00:00",
				dateTo: "23/04/2013",
				timeTo: "00:00",
				modificationDate: "2012-04-23T03:00Z",
				links: []
			}],
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/election_events/1/ballots/id/1"
			}]
		}],
		links: []
	};

	res.send(result);
});

//election setup / ballot box

app.get('/ov-configuration/api/election_events/:id/ballot_boxes', function (req, res) {

	var id = req.params.id;

	var entities = [{
		resourceId: "1",
		electionEventId: id,
		ballotId: "23",
		electoralAuthorityId: "1",
		title: "Anargiroi Ballot Box A",
		alias: "VOTA",
		test: true,
		status: "New",
		description: "The Ballot box for Ecological issue 1",
		modificationDate: "2012-04-23T03:00Z",
		links: [{
			rel: "self",
			href: "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/1"
		}]
	}, {
		resourceId: "312",
		electionEventId: id,
		ballotId: "45",
		electoralAuthorityId: "1",
		title: "Ecological Ballot box E",
		alias: "VOTE",
		test: false,
		status: "VOTING",
		description: "The Ballot box for Ecological issue 5",
		modificationDate: "2012-04-23T03:00Z",
		links: [{
			rel: "self",
			href: "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/312"
		}]
	}];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.param('offset'), 10) || 0;
	var size = parseInt(req.param('size'), 10) || 5;
	var orderBy = req.param('orderFieldName');
	var orderDir = req.param('orderDirection');
	var basicSearch = req.param('basicSearch');
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}

	var electionEventId = id;
	var electionEventTitle = "Some election event"

	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		"electionEventId": electionEventId,
		"electionEventTitle": electionEventTitle,
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};

	if (id == 2) result = {};

	res.send(result);

});

//election setup / new ballot box

app.post('/ov-configuration/api/election_events/:id/ballot_boxes', function (req, res) {

	var event = req.params.id;


	var result = {
		electionEventId: event,
		id: 9
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / get single ballot box

app.get('/ov-configuration/api/election_events/:event/ballot_boxes/id/:id', function (req, res) {
	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "BallotBox",
		electionEventTitle: "Dat super election event",
		electionEventDateFrom: "13/4/2015",
		electionEventTimeFrom: "13:12",
		electionEventDateTo: "15/4/2015",
		electionEventTimeTo: "15:20",
		errors: [],
		entities: [{
			resourceId: id,
			electionEventId: event,
			title: "    ",
			alias: "BBOX",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			dateFrom: "13/4/2015",
			timeFrom: "13:12",
			dateTo: "15/4/2015",
			timeTo: "15:20",
			modificationDate: "2012-04-23T03:00Z",
			type: "BALLOT_BOX",
			test: false,
			boundBallot: {
				resourceId: "1",
				electionEventId: "1",
				title: "Anargiroi Ballot A",
				alias: "VOTA",
				status: "New",
				description: "The Anargiroi for Ecological issue 1",
				modificationDate: "2012-04-23T03:00Z",
				boundContests: [],
				boundBallotBoxes: [],
				links: []
			},
			boundElectoralAuthority: {
				resourceId: "10011",
				electionEventId: "1",
				title: "Electoral Authority 12",
				alias: "EAA12",
				status: "New",
				description: "Electoral Authority Description 12",
				modificationDate: "2012-04-23T03:00Z",
				electoralBoardMembers: [],
				boundBallotBoxes: [],
				links: []
			},
			boundVotingCardSets: [{
				resourceId: "246",
				electionEventId: "1",
				ballotBoxId: "1",
				title: "Ekali Voting Card Set B",
				alias: "VC1",
				status: "New",
				description: "The Ekali for Ecological issue 2",
				modificationDate: "2012-04-23T03:00Z",
				links: []
			}, {
				resourceId: "246",
				electionEventId: "1",
				ballotBoxId: "1",
				title: "Ekali Voting Card Set C",
				alias: "VC2",
				status: "New",
				description: "The Ekali for Ecological issue 2",
				modificationDate: "2012-04-23T03:00Z",
				links: []
			}, {
				resourceId: "246",
				electionEventId: "1",
				ballotBoxId: "1",
				title: "Ekali Voting Card Set D",
				alias: "VC3",
				status: "New",
				description: "The Ekali for Ecological issue 2",
				modificationDate: "2012-04-23T03:00Z",
				links: []
			}],
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/election_events/" + event + "/ballot_boxes/id/" + id
			}]
		}],
		links: []
	};

	res.send(result);
});

//election setup / update ballot box

app.put('/ov-configuration/api/election_events/:event/ballot_boxes/id/:id', function (req, res) {

	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "BallotBox",
		electionEventTitle: "Dat super election event",
		electionEventDateFrom: "13/4/2015",
		electionEventTimeFrom: "13:12",
		electionEventDateTo: "15/4/2015",
		electionEventTimeTo: "15:20",
		errors: [],
		entities: [{
			resourceId: id,
			electionEventId: event,
			title: "Anargiroi Ballot Box A",
			alias: "BBOX",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			dateFrom: "13/4/2015",
			timeFrom: "13:12",
			dateTo: "15/4/2015",
			timeTo: "15:20",
			modificationDate: "2012-04-23T03:00Z",
			type: "BALLOT_BOX",
			test: true,
			boundBallot: {
				resourceId: "1",
				electionEventId: "1",
				title: "Anargiroi Ballot A",
				alias: "VOTA",
				status: "New",
				description: "The Anargiroi for Ecological issue 1",
				modificationDate: "2012-04-23T03:00Z",
				boundContests: [],
				boundBallotBoxes: [],
				links: []
			},
			boundElectoralAuthority: {
				resourceId: "10011",
				electionEventId: "1",
				title: "Electoral Authority 12",
				alias: "EAA12",
				status: "New",
				description: "Electoral Authority Description 12",
				modificationDate: "2012-04-23T03:00Z",
				electoralBoardMembers: [],
				boundBallotBoxes: [],
				links: []
			},
			boundVotingCardSets: [{
				resourceId: "246",
				electionEventId: "1",
				ballotBoxId: "1",
				title: "Ekali Voting Card Set B",
				alias: "VC1",
				status: "New",
				description: "The Ekali for Ecological issue 2",
				modificationDate: "2012-04-23T03:00Z",
				links: []
			}, {
				resourceId: "246",
				electionEventId: "1",
				ballotBoxId: "1",
				title: "Ekali Voting Card Set C",
				alias: "VC2",
				status: "New",
				description: "The Ekali for Ecological issue 2",
				modificationDate: "2012-04-23T03:00Z",
				links: []
			}, {
				resourceId: "246",
				electionEventId: "1",
				ballotBoxId: "1",
				title: "Ekali Voting Card Set D",
				alias: "VC3",
				status: "New",
				description: "The Ekali for Ecological issue 2",
				modificationDate: "2012-04-23T03:00Z",
				links: []
			}],
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/election_events/" + event + "/ballot_boxes/id/" + id
			}]
		}],
		links: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / get unbound votations for ballot

app.post('/ov-configuration/api/election_events/:id/ballots/unbound_contests', function (req, res) {

	var id = req.params.id;

	var entities = [{
		resourceId: 1,
		title: 'Summer Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 2,
		title: 'Winter Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 3,
		title: 'Spring Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 5,
		title: 'Summer Votation 2013',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 1,
		title: 'Summer Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 2,
		title: 'Winter Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 3,
		title: 'Spring Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 5,
		title: 'Summer Votation 2013',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 1,
		title: 'Summer Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 2,
		title: 'Winter Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 3,
		title: 'Spring Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 5,
		title: 'Summer Votation 2013',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 1,
		title: 'Summer Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 2,
		title: 'Winter Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 3,
		title: 'Spring Votation 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}, {
		resourceId: 5,
		title: 'Summer Votation 2013',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id,
		type: "VOTATION"
	}

	];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.param('offset'), 10) || 0;
	var size = parseInt(req.param('size'), 10) || 5;
	var orderBy = req.param('orderFieldName');
	var orderDir = req.param('orderDirection');
	var basicSearch = req.param('basicSearch');
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}

	var electionEventId = id;
	var electionEventTitle = "Some election event"

	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;


	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		"electionEventId": electionEventId,
		"electionEventTitle": electionEventTitle,
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};

	res.send(result);

});

//election setup / get unbound ballots for votation

app.post('/ov-configuration/api/election_events/:id/contests/unbound_ballots', function (req, res) {

	var id = req.params.id;

	var entities = [{
		resourceId: 1,
		title: 'Summer ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 2,
		title: 'Winter ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 3,
		title: 'Spring ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 4,
		title: 'Spring ballot 2014',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 5,
		title: 'Summer ballot 2013',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 1,
		title: 'Summer ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 2,
		title: 'Winter ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 3,
		title: 'Spring ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 4,
		title: 'Spring ballot 2014',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 5,
		title: 'Summer ballot 2013',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 1,
		title: 'Summer ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 2,
		title: 'Winter ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 3,
		title: 'Spring ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 4,
		title: 'Spring ballot 2014',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 5,
		title: 'Summer ballot 2013',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 1,
		title: 'Summer ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 2,
		title: 'Winter ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 3,
		title: 'Spring ballot 2015',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 4,
		title: 'Spring ballot 2014',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 5,
		title: 'Summer ballot 2013',
		alias: 'c1',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}

	];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.param('offset'), 10) || 0;
	var size = parseInt(req.param('size'), 10) || 5;
	var orderBy = req.param('orderFieldName');
	var orderDir = req.param('orderDirection');
	var basicSearch = req.param('basicSearch');
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}

	var electionEventTitle = "Some election event"

	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		"electionEventTitle": electionEventTitle,
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};

	res.send(result);

});

//election setup / ballot unbound ballot boxes

app.post('/ov-configuration/api/ballots/:id/unbound_ballot_boxes', function (req, res) {

	var id = req.params.id;

	var entities = [{
		"resourceId": "122",
		"electionEventId": "1",
		"ballotId": "1",
		"electoralAuthorityId": "1",
		"title": "Anargiroi Ballot Box A",
		"alias": "VOTA",
		"status": "New",
		"description": "The Anargiroi for Ecological issue 1",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": true,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/122"
		}]
	}, {
		"resourceId": "246",
		"electionEventId": "1",
		"ballotId": "1",
		"electoralAuthorityId": "1",
		"title": "Ekali Ballot Box B",
		"alias": "VOTB",
		"status": "New",
		"description": "The Ekali for Ecological issue 2",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": false,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/246"
		}]
	}, {
		"resourceId": "167",
		"electionEventId": "1",
		"ballotId": null,
		"electoralAuthorityId": null,
		"title": "Kifisia Ballot Box L",
		"alias": "VOTL",
		"status": "New",
		"description": "The Kifisia for Ecological issue 12",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": false,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/167"
		}]
	}, {
		"resourceId": "322",
		"electionEventId": "1",
		"ballotId": "1",
		"electoralAuthorityId": null,
		"title": "Nea Smyrini Ballot Box C",
		"alias": "VOTC",
		"status": "New",
		"description": "The Smyrini for Ecological issue 3",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": false,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/322"
		}]
	}, {
		"resourceId": "134",
		"electionEventId": "1",
		"ballotId": null,
		"electoralAuthorityId": "1",
		"title": "Pagkrati Ballot Box J",
		"alias": "VOTJ",
		"status": "New",
		"description": "The Pagkrati for Ecological issue 10",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": false,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/134"
		}]
	}];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.param('offset'), 10) || 0;
	var size = parseInt(req.param('size'), 10) || 5;
	var orderBy = req.param('orderFieldName');
	var orderDir = req.param('orderDirection');
	var basicSearch = req.param('basicSearch');
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}

	var electionEventId = id;
	var electionEventTitle = "Some election event"

	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;


	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		"electionEventId": electionEventId,
		"electionEventTitle": electionEventTitle,
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};

	if (id == 2) result = {};

	res.send(result);

});

app.use(function (req, res, next) {
	req.socket.on("error", function () {

	});
	res.socket.on("error", function () {

	});
	next();
});

//start up
//--------
var port = process.argv[2] || 8000;
app.listen(port);

// selection setup / voting card sets list

app.get('/ov-configuration/api/election_events/:id/voting_card_sets', function (req, res) {

	var id = req.params.id;

	var entities = [{
		resourceId: 1,
		title: 'Voting Card Set 1',
		alias: '201501',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 2,
		title: 'Voting Card Set 2',
		alias: '2015extra',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 3,
		title: 'Voting Card Set 3',
		alias: '201502',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 4,
		title: 'Voting Card Set 4',
		alias: '2015loc',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 5,
		title: 'Voting Card Set 5',
		alias: 'VC5',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 6,
		title: 'Voting Card Set 6',
		alias: 'VC6',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 7,
		title: 'Voting Card Set 7',
		alias: 'VC7',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 8,
		title: 'Voting Card Set 8',
		alias: 'VC8',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 9,
		title: 'Voting Card Set 9',
		alias: 'VC9',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 10,
		title: 'Voting Card Set 10',
		alias: 'VC10',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 11,
		title: 'Voting Card Set 11',
		alias: 'VC11',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 12,
		title: 'Voting Card Set 12',
		alias: 'VC12',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.query.offset, 10);
	var size = parseInt(req.query.size, 10);
	var orderBy = req.query.orderFieldName;
	var orderDir = req.query.orderDirection;
	var basicSearch = req.query.basicSearch;
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}


	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};
	res.send(result);
});

// election setup / voting card set

app.post('/ov-configuration/api/election_events/:id/voting_card_sets', function (req, res) {

	var event = req.params.id;

	var result = {
		electionEventId: event,
		id: 9
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / voting card set item
//---------------------------------------------------------
app.get('/ov-configuration/api/election_events/:event/voting_card_sets/id/:id', function (req, res) {

	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "VotingCardSet",
		electionEventTitle: null,
		errors: [],
		entities: [{
			resourceId: "1",
			electionEventId: "1",
			title: "Anargiroi Voting Card Set A",
			alias: "VCS1",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			requestedVotingCardsNumber: 1111,
			modificationDate: "2012-04-23T03:00Z",
			type: "VOTINGCARDSET",
			boundBallotBox: {
				resourceId: "552",
				electionEventId: "1",
				title: "Egaleo Ballot Box E",
				alias: "VOTE",
				status: "New",
				description: "The Egaleo for Ecological issue 5",
				dateFrom: "23/04/2012",
				timeFrom: "00:00",
				dateTo: "23/04/2013",
				timeTo: "00:00",
				modificationDate: "2012-04-23T03:00Z",
				boundVotingCardSets: [],
				boundBallot: null,
				boundElectoralAuthority: null,
				links: []
			},
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/election_events/1/voting_card_sets/id/1"
			}]
		}],
		links: []
	};

	if (id == '000') {
		res.status(404).send('Not Found!');
	} else {
		res.send(result);
	}
});


//election setup / update ballot box

app.put('/ov-configuration/api/election_events/:event/voting_card_sets/id/:id', function (req, res) {

	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "VotingCardSet",
		electionEventTitle: null,
		errors: [],
		entities: [{
			resourceId: "1",
			electionEventId: "1",
			title: "Anargiroi Voting Card Set A",
			alias: "VCS1",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			requestedVotingCardsNumber: 1111,
			modificationDate: "2012-04-23T03:00Z",
			type: "VOTINGCARDSET",
			boundBallotBox: {
				resourceId: "552",
				electionEventId: "1",
				title: "Egaleo Ballot Box E",
				alias: "VOTE",
				status: "New",
				description: "The Egaleo for Ecological issue 5",
				dateFrom: "23/04/2012",
				timeFrom: "00:00",
				dateTo: "23/04/2013",
				timeTo: "00:00",
				modificationDate: "2012-04-23T03:00Z",
				boundVotingCardSets: [],
				boundBallot: null,
				boundElectoralAuthority: null,
				links: []
			},
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/election_events/1/voting_card_sets/id/1"
			}]
		}],
		links: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / get unbound voting card sets for ballot box

app.post('/ov-configuration/api/ballot_boxes/:id/unbound_voting_card_sets', function (req, res) {

	var id = req.params.id;

	var entities = [{
		resourceId: 1,
		title: 'Summer Voting Card Set 2015',
		alias: 'c1',
		status: 'New',
		ballotId: 1,
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 2,
		title: 'Winter Voting Card Set 2015',
		alias: 'c1',
		status: 'New',
		ballotId: 1,
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 3,
		title: 'Spring Voting Card Set 2015',
		alias: 'c1',
		status: 'New',
		ballotId: 1,
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 4,
		title: 'Spring Voting Card Set 2014',
		alias: 'c1',
		status: 'New',
		ballotId: 1,
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}, {
		resourceId: 5,
		title: 'Summer Voting Card Set 2013',
		alias: 'c1',
		status: 'New',
		ballotId: 1,
		description: 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": 1
	}];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.param('offset'), 10) || 0;
	var size = parseInt(req.param('size'), 10) || 5;
	var orderBy = req.param('orderFieldName');
	var orderDir = req.param('orderDirection');
	var basicSearch = req.param('basicSearch');
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}

	var electionEventTitle = "Some election event"

	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		"electionEventTitle": electionEventTitle,
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};

	res.send(result);

});

// selection setup / electoral authority list

app.get('/ov-configuration/api/election_events/:id/electoral_authorities', function (req, res) {

	var id = req.params.id;

	var entities = [{
		resourceId: 1,
		title: 'Electoral Authority 1',
		alias: '201501',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 2,
		title: 'Electoral Authority 2',
		alias: '2015extra',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 3,
		title: 'Electoral Authority 3',
		alias: '201502',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 4,
		title: 'Electoral Authority 4',
		alias: '2015loc',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 5,
		title: 'Electoral Authority 5',
		alias: 'VC5',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 6,
		title: 'Electoral Authority 6',
		alias: 'VC6',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 7,
		title: 'Electoral Authority 7',
		alias: 'VC7',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 8,
		title: 'Electoral Authority 8',
		alias: 'VC8',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 9,
		title: 'Electoral Authority 9',
		alias: 'VC9',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 10,
		title: 'Electoral Authority 10',
		alias: 'VC10',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 11,
		title: 'Electoral Authority 11',
		alias: 'VC11',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}, {
		resourceId: 12,
		title: 'Electoral Authority 12',
		alias: 'VC12',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z',
		"electionEventId": id
	}];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.query.offset, 10);
	var size = parseInt(req.query.size, 10);
	var orderBy = req.query.orderFieldName;
	var orderDir = req.query.orderDirection;
	var basicSearch = req.query.basicSearch;
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}


	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};
	res.send(result);
});

//election setup / electoral authority item
//---------------------------------------------------------
app.get('/ov-configuration/api/election_events/:event/electoral_authorities/id/:id', function (req, res) {

	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "ElectoralAuthority",
		electionEventTitle: null,
		errors: [],
		entities: [{
			resourceId: "1",
			electionEventId: "1",
			title: "Anargiroi Electoral Authority A",
			alias: "EA1",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			modificationDate: "2012-04-23T03:00Z",
			minimumThreshold: 1,
			electoralBoardMembers: [{
				"memberName": "Nikos Raptis",
				order: 0
			}, {
				"memberName": "Alex Gafner",
				order: 1
			}],
			boundBallotBoxes: [{
				"resourceId": "134",
				"electionEventId": "1",
				"ballotId": null,
				"electoralAuthorityId": "1",
				"title": "Pagkrati Ballot Box J",
				"alias": "VOTJ",
				"status": "New",
				"description": "The Pagkrati for Ecological issue 10",
				"dateFrom": "23/04/2012",
				"timeFrom": "00:00",
				"dateTo": "23/04/2013",
				"timeTo": "00:00",
				"modificationDate": "2012-04-23T03:00Z",
				links: []
			}],
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/election_events/" + event + "/electoral_authorities/id/" + id
			}]
		}],
		links: []
	};

	if (id == '000') {
		res.status(404).send('Not Found!');
	} else {
		res.send(result);
	}
});

//election setup / new electoral authority

app.post('/ov-configuration/api/election_events/:id/electoral_authorities', function (req, res) {

	var event = req.params.id;

	var result = {
		electionEventId: event,
		id: 9
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / update electoral authority

app.put('/ov-configuration/api/election_events/:event/electoral_authorities/id/:id', function (req, res) {

	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "ElectoralAuthority",
		electionEventTitle: null,
		errors: [],
		entities: [{
			resourceId: "1",
			electionEventId: "1",
			title: "Anargiroi Electoral Authority A",
			alias: "EA1",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			modificationDate: "2012-04-23T03:00Z",
			minimumThreshold: 1,
			electoralBoardMembers: [{
				"memberName": "Nikos Raptis",
				order: 0
			}, {
				"memberName": "Alex Gafner",
				order: 1
			}],
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/election_events/" + event + "/electoral_authorities/id/" + id
			}]
		}],
		links: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / electoral authorities unbound ballot boxes

app.post('/ov-configuration/api/electoral_authorities/:id/unbound_ballot_boxes', function (req, res) {

	var id = req.params.id;

	var entities = [{
		"resourceId": "122",
		"electionEventId": "1",
		"ballotId": "1",
		"electoralAuthorityId": "1",
		"title": "Anargiroi Ballot Box A",
		"alias": "VOTA",
		"status": "New",
		"description": "The Anargiroi for Ecological issue 1",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": true,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/122"
		}]
	}, {
		"resourceId": "246",
		"electionEventId": "1",
		"ballotId": "1",
		"electoralAuthorityId": "1",
		"title": "Ekali Ballot Box B",
		"alias": "VOTB",
		"status": "New",
		"description": "The Ekali for Ecological issue 2",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": false,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/246"
		}]
	}, {
		"resourceId": "167",
		"electionEventId": "1",
		"ballotId": null,
		"electoralAuthorityId": null,
		"title": "Kifisia Ballot Box L",
		"alias": "VOTL",
		"status": "New",
		"description": "The Kifisia for Ecological issue 12",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": false,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/167"
		}]
	}, {
		"resourceId": "322",
		"electionEventId": "1",
		"ballotId": "1",
		"electoralAuthorityId": "1",
		"title": "Nea Smyrini Ballot Box C",
		"alias": "VOTC",
		"status": "New",
		"description": "The Smyrini for Ecological issue 3",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": false,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/322"
		}]
	}, {
		"resourceId": "134",
		"electionEventId": "1",
		"ballotId": null,
		"electoralAuthorityId": null,
		"title": "Pagkrati Ballot Box J",
		"alias": "VOTJ",
		"status": "New",
		"description": "The Pagkrati for Ecological issue 10",
		"dateFrom": "23/04/2012",
		"timeFrom": "00:00",
		"dateTo": "23/04/2013",
		"timeTo": "00:00",
		"modificationDate": "2012-04-23T03:00Z",
		"test": false,
		"links": [{
			"rel": "self",
			"href": "http://localhost:8080/ov-configuration/api/election_events/1/ballot_boxes/id/134"
		}]
	}];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.param('offset'), 10) || 0;
	var size = parseInt(req.param('size'), 10) || 5;
	var orderBy = req.param('orderFieldName');
	var orderDir = req.param('orderDirection');
	var basicSearch = req.param('basicSearch');
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}

	var electionEventId = id;
	var electionEventTitle = "Some election event"

	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;


	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		"electionEventId": electionEventId,
		"electionEventTitle": electionEventTitle,
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};

	if (id == 2) result = {};

	res.send(result);

});

app.delete('/ov-configuration/api/election_events/:id/voting_card_sets', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'VotingCardSet',
		notRemovedEntities: [],
		errors: []
	};

	if (request.idsToRemove && request.idsToRemove.length === 5) {
		result.notRemovedEntities = [{
			resourceId: 1,
			title: 'Voting Card Set 1',
			alias: '201501',
			status: 'New',
			description: 'Lorem ipsum dolor sit amet, consectetur.',
			modificationDate: '2015-03-23T15:23Z',
			"electionEventId": id
		}, {
			resourceId: 2,
			title: 'Voting Card Set 2',
			alias: '2015extra',
			status: 'New',
			description: 'Lorem ipsum dolor sit amet, consectetur.',
			modificationDate: '2015-03-23T15:23Z',
			"electionEventId": id
		}, {
			resourceId: 3,
			title: 'Voting Card Set 3',
			alias: '201502',
			status: 'New',
			description: 'Lorem ipsum dolor sit amet, consectetur.',
			modificationDate: '2015-03-23T15:23Z',
			"electionEventId": id
		}];
		result.errors = [{
			'field': 'title',
			'value': 'title 1',
			'code': 'could.not.delete.entity'
		}, {
			'field': 'title',
			'value': 'title 2',
			'code': 'could.not.delete.entity'
		}, {
			'field': 'title',
			'value': 'title 3',
			'code': 'could.not.delete.entity'
		}]
	}

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events/:id/ballot_boxes', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'BallotBox',
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events/:id/electoral_authorities', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'ElectoralAuthority',
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events/:id/ballots', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'Ballot',
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events/:id/contests', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'Votation',
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'ElectionEvent',
		entitiesNotRemoved: [],
		errors: []
	};

	if (request.idsToRemove && request.idsToRemove.length === 2) {
		result.entitiesNotRemoved = [{
			resourceId: "1",
			title: "Athens Election Event 2014",
			alias: "ATHEE2014",
			status: "New",
			description: "The election Event of Athens",
			modificationDate: "23/04/2000 00:00",
			dateFrom: "23/04/2012",
			timeFrom: "00:00",
			dateTo: "23/04/2013",
			timeTo: "00:00",
			links: []
		}, {
			resourceId: "2",
			title: "Barcelona ElectionEvent",
			alias: "BCNEE",
			tatus: "New",
			description: "Barcelona election Event",
			modificationDate: "23/04/2001 00:00",
			dateFrom: "23/04/2012",
			timeFrom: "00:00",
			dateTo: "23/04/2013",
			timeTo: "00:00",
			links: []
		}];
	}

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/administration_authorities', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'AdministrationAuthority',
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/election_events/:id/ballot_boxes/has_bindings', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/election_events/:id/electoral_authorities/has_bindings', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/election_events/:id/ballots/has_bindings', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/election_events/:id/contests/has_bindings', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/election_events/has_bindings', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/administration_authorities/has_bindings/all', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/election_events/:id/ballot_boxes/has_bindings/all', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/election_events/:id/electoral_authorities/has_bindings/all', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/election_events/:id/ballots/has_bindings/all', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.post('/ov-configuration/api/election_events/:id/contests/has_bindings/all', function (req, res) {

	var result = {
		hasBindings: true
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});


//election setup / admin board list
//---------------------------------------------------------

app.get('/ov-configuration/api/administration_authorities', function (req, res) {

	var entities = require('./responses/admin-authorities/entities.json');

	// handle server side pagination, sort and filter
	var offset = parseInt(req.query.offset, 10) || 0;
	var size = parseInt(req.query.size, 10);
	var orderBy = req.query.orderFieldName;
	var orderDir = req.query.orderDirection;
	var basicSearch = req.query.basicSearch;
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}


	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};
	res.send(result);
});

//election setup / administration authority item
//---------------------------------------------------------
app.get('/ov-configuration/api/administration_authorities/id/:id', function (req, res) {

	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "AdministrationAuthority",
		errors: [],
		entities: [{
			resourceId: "1",
			electionEventId: "1",
			title: "Anargiroi Administration Authority A",
			alias: "AA1",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			modificationDate: "2012-04-23T03:00Z",
			minimumThreshold: 1,
			administrationBoardMembers: [{
				"memberName": "Nikos Raptis",
				order: 0
			}, {
				"memberName": "Alex Gafner",
				order: 1
			}],
			boundElectionEvents: [{
				resourceId: 1,
				title: 'Summer 2015 Election',
				alias: '201501',
				status: 'New',
				description: 'Lorem ipsum dolor sit amet, consectetur.',
				modificationDate: '2015-03-23T15:23Z'
			}, {
				resourceId: 2,
				title: '2015 Extraordinary referendum',
				alias: '2015extra',
				status: 'New',
				description: 'Lorem ipsum dolor sit amet, consectetur.',
				modificationDate: '2015-03-23T15:23Z'
			}],
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/administration_authorities/id/" + id
			}]
		}],
		links: []
	};

	if (id == '000') {
		res.status(404).send('Not Found!');
	} else {
		res.send(result);
	}
});

//election setup / new administration authority

app.post('/ov-configuration/api/administration_authorities', function (req, res) {

	var event = req.params.id;

	var result = {
		id: 9
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / update administration authority

app.put('/ov-configuration/api/administration_authorities/id/:id', function (req, res) {

	var event = req.params.event;
	var id = req.params.id;

	var result = {
		resourceType: "AdministrationAuthority",
		electionEventTitle: null,
		errors: [],
		entities: [{
			resourceId: "1",
			electionEventId: "1",
			title: "Anargiroi Administration Authority A",
			alias: "AA1",
			status: "New",
			description: "The Anargiroi for Ecological issue 1",
			modificationDate: "2012-04-23T03:00Z",
			minimumThreshold: 1,
			electoralBoardMembers: [{
				"memberName": "Nikos Raptis",
				order: 0
			}, {
				"memberName": "Alex Gafner",
				order: 1
			}],
			links: [{
				rel: "self",
				href: "http://localhost/ov-configuration/api/administration_authorities/id/" + id
			}]
		}],
		links: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

//election setup / administration authorities unbound election events

app.post('/ov-configuration/api/administration_authorities/:id/unbound_election_events', function (req, res) {

	var id = req.params.id;

	var entities = [{
		resourceId: 1,
		title: 'Summer 2015 Election',
		alias: '201501',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z'
	}, {
		resourceId: 2,
		title: '2015 Extraordinary referendum',
		alias: '2015extra',
		status: 'New',
		description: 'Lorem ipsum dolor sit amet, consectetur.',
		modificationDate: '2015-03-23T15:23Z'
	}];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.param('offset'), 10) || 0;
	var size = parseInt(req.param('size'), 10) || 5;
	var orderBy = req.param('orderFieldName');
	var orderDir = req.param('orderDirection');
	var basicSearch = req.param('basicSearch');
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}


	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;


	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};

	if (id == 2) result = {};

	res.send(result);

});

// voting cards

app.get('/ov-configuration/api/election_events/:event/voting_cards/query', function (req, res) {

	var entities = [{
		"resourceId": "vcid103",
		"electionEventId": "1",
		"votingCardSetId": "vercardsetid103",
		"status": "NOT_SENT",
		"statusDetails": "WRONG_BALLOT_CASTING_KEY"
	}, {
		"resourceId": "vcid104",
		"electionEventId": "1",
		"votingCardSetId": "vercardsetid104",
		"status": "NOT_SENT",
		"statusDetails": "WRONG_BALLOT_CASTING_KEY"
	}, {
		"resourceId": "vcid105",
		"electionEventId": "1",
		"votingCardSetId": "vercardsetid105",
		"status": "NOT_SENT",
		"statusDetails": "WRONG_BALLOT_CASTING_KEY"
	}, {
		"resourceId": "vcid11",
		"electionEventId": "1",
		"votingCardSetId": "vercardsetid11",
		"status": "NOT_SENT",
		"statusDetails": "WRONG_BALLOT_CASTING_KEY"
	}, {
		"resourceId": "vcid12",
		"electionEventId": "1",
		"votingCardSetId": "vercardsetid12",
		"status": "NOT_SENT",
		"statusDetails": "WRONG_BALLOT_CASTING_KEY"
	}];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.query.offset, 10) || 0;
	var size = parseInt(req.query.size, 10);
	var orderBy = req.query.orderFieldName;
	var orderDir = req.query.orderDirection;
	var basicSearch = req.query.basicSearch;
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}


	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};
	res.send(result);
});

app.put('/ov-configuration/api/election_events/:event/voting_cards/block', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'VotingCard',
		entitiesNotBlocked: ['vcid12'],
		numberOfEntitiesNotBlocked: 1,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/ballot_boxes/lock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'BallotBox',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/ballot_boxes/unlock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'BallotBox',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/voting_card_sets/lock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'VotingCardSet',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/voting_card_sets/unlock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'VotingCardSet',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/ballots/lock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'Ballot',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/ballots/unlock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'Ballot',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/contests/lock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'Votation',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/contests/unlock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'Votation',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/electoral_authorities/lock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'ElectoralAuthority',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:event/electoral_authorities/unlock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'ElectoralAuthority',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/administration_authorities/lock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'BallotBox',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/administration_authorities/unlock', function (req, res) {

	var event = req.params.event;
	var request = req.body;

	var result = {
		resourceType: 'BallotBox',
		entitiesNotLocked: [],
		numberOfEntitiesNotFound: [],
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.get('/ov-configuration/api/election_events/:electionEventId/content/locale/settings', function (req, res) {
	var result = {
		"defaultContentLocale": "fr-CH",
		"supportedContentLocales": [
			"fr-CH",
			"de-CH",
			"it-CH",
			"rm-CH"
		]
	};

	res.send(result);
});

app.post('/ov-configuration/api/data/imports/json/file/all_entities', upload.single('file'), function (req, res) {
	setTimeout(function () {
		if (req.file.originalname && req.file.originalname.indexOf('error') > -1) {
			return res.status(500).json({
				error: 'Invalid file'
			});
		} else {
			return res.status(200).send(req.file);
		}
	}, 3000);
});

app.get('/ov-configuration/api/data/imports', function (req, res) {

	var entities = [{
		"resourceId": "20",
		"name": "Import 1",
		"log": "Upload Failed - try again!",
		"status": "FAILED",
		"modificationDate": "14/01/2016 13:21"
	}, {
		"resourceId": "33",
		"name": "Import 2",
		"log": "Upload Complete without errors",
		"status": "IMPORTED",
		"modificationDate": "15/01/2016 13:21"
	}, {
		"resourceId": "44",
		"name": "Import 3",
		"log": "Upload failed, again...",
		"status": "FAILED",
		"modificationDate": "16/01/2016 13:21"
	}];

	// handle server side pagination, sort and filter
	var offset = parseInt(req.query.offset, 10) || 0;
	var size = parseInt(req.query.size, 10);
	var orderBy = req.query.orderFieldName;
	var orderDir = req.query.orderDirection;
	var basicSearch = req.query.basicSearch;
	if (basicSearch) {
		basicSearch = basicSearch.toLowerCase();
	}


	// filter
	var dataset = basicSearch ? entities.filter(function (x) {
		return x.alias.toLowerCase().indexOf(basicSearch) > -1 || x.title.toLowerCase().indexOf(basicSearch) > -1;
	}) : entities;

	// sort
	dataset = orderBy ? dataset.sort(sortBy(orderBy, orderDir)) : dataset;

	var page = dataset.slice(offset * size, offset * size + size);
	var result = {
		pagination: {
			offset: offset,
			count: dataset.length,
			limit: size
		},
		sort: {
			"orderFieldName": orderBy,
			"orderDirection": orderDir
		},
		errors: [],
		entities: page
	};
	res.send(result);
});

app.delete('/ov-configuration/api/data/imports', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'Import',
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:electionEventId/contests/lock/all', function (req, res) {

	var event = req.params.electionEventId;
	var request = req.body;

	var result = {
		resourceType: 'Contest',
		idsNotReady: [],
		numberOfEntitiesNotFound: 0,
		numberOfEntitiesNotReady: 0,
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:electionEventId/ballots/lock/all', function (req, res) {

	var event = req.params.electionEventId;
	var request = req.body;

	var result = {
		resourceType: 'Ballot',
		idsNotReady: [],
		numberOfEntitiesNotFound: 0,
		numberOfEntitiesNotReady: 0,
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:electionEventId/ballot_boxes/lock/all', function (req, res) {

	var event = req.params.electionEventId;
	var request = req.body;

	var result = {
		resourceType: 'BallotBox',
		idsNotReady: [],
		numberOfEntitiesNotFound: 0,
		numberOfEntitiesNotReady: 0,
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:electionEventId/electoral_authorities/lock/all', function (req, res) {

	var event = req.params.electionEventId;
	var request = req.body;

	var result = {
		resourceType: 'ElectoralAuthority',
		idsNotReady: [],
		numberOfEntitiesNotFound: 0,
		numberOfEntitiesNotReady: 0,
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.put('/ov-configuration/api/election_events/:electionEventId/voting_card_sets/lock/all', function (req, res) {

	var event = req.params.electionEventId;
	var request = req.body;

	var result = {
		resourceType: 'VotingCardSet',
		idsNotReady: [],
		numberOfEntitiesNotFound: 0,
		numberOfEntitiesNotReady: 0,
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events/:id/voting_card_sets/all', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'VotingCardSet',
		numberOfLockedEntities: 0,
		numberOfEntitiesWithLockedChildren: 0,
		idsNotDeleted: [],
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events/:id/ballot_boxes/all', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'BallotBox',
		numberOfLockedEntities: 0,
		numberOfEntitiesWithLockedChildren: 0,
		idsNotDeleted: [],
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events/:id/electoral_authorities/all', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'ElectoralAuthority',
		numberOfLockedEntities: 0,
		numberOfEntitiesWithLockedChildren: 0,
		idsNotDeleted: [],
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events/:id/ballots/all', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'Ballot',
		numberOfLockedEntities: 0,
		numberOfEntitiesWithLockedChildren: 0,
		idsNotDeleted: [],
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.delete('/ov-configuration/api/election_events/:id/contests/all', function (req, res) {

	var id = req.params.id;
	var request = req.body;
	var result = {
		resourceType: 'Contest',
		numberOfLockedEntities: 0,
		numberOfEntitiesWithLockedChildren: 0,
		idsNotDeleted: [],
		totalEntities: 10,
		errors: []
	};

	res.send(result);
	//res.status(403).send('Forbidden!');
});

app.get('/ov-configuration/api/election_events/:electionEventId/voting_cards/download_inactive', function (req, res) {
	setTimeout(function () {
		return res.status(200).header('Inactive-Voting-Cards-Filename', 'inactive_voting_cards_2016-04-12_10-34-20.csv').send('test');
	}, 3000);
});

//misc utils
function sortBy(key, dir) {
	var moveSmaller = dir === 'DESC' ? 1 : -1;
	var moveLarger = dir === 'DESC' ? -1 : 1;
	return function (a, b) {
		if (a[key] < b[key]) {
			return moveSmaller;
		}
		if (a[key] > b[key]) {
			return moveLarger;
		}
		return 0;
	};
}
