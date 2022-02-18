/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
#!/usr/
bin / env
node

// voting portal mock server & webapp

const rootpath = 'build';
var ports = {
	backend: 8000,
	frontend: 3000
};

var child_proc = require('child_process');
var freddie = require('freddie');

var backend = child_proc.spawn('node', ['mockserver.js', ports.backend], {
	stdio: 'inherit',
	detached: true
});
console.log('Mock backend started on port ' + ports.backend);


freddie({
	'root': rootpath,
	'port': ports.frontend,
	'proxy': {
		'/ov-configuration': 'http://localhost:' + ports.backend + '/ov-configuration',
	}
});

process.stdin.resume();

process.on('SIGINT', function () {
	console.log('\nKilling backend ...');
	backend.kill();
	process.exit();
});
