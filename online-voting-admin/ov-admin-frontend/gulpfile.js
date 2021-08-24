/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
const gulp = require('gulp');
const del = require('del');
const {notificationTask} = require('./tasks/helpers');
const tar = require('gulp-tar');
const gzip = require('gulp-gzip');

const {
	getCommandArguments,
	addVersionToFilename,
	handleTaskSequenceError,
} = require('./tasks/helpers');

const paths = require('./paths.json');

require('./tasks/compile-js');
require('./tasks/compile-views');
require('./tasks/compile-sass');
require('./tasks/compile-index');
require('./tasks/compile-i18n');
require('./tasks/proxy-servers');

gulp.task('clean', () =>
	del([paths.global.build, paths.global.dist, paths.global.release])
);

gulp.task('lint', (done) => {
	const sanityCheckTasks = [];
	if (!getCommandArguments()['skip-linting']) {
		sanityCheckTasks.push([
			'js-lint',
			'views-lint',
		]);
	} else {
		console.log('[!] Linting skipped [!]');
	}

	if (!sanityCheckTasks.length) {
		done();
		return;
	}

	gulp.series(
		...sanityCheckTasks
	);

	handleTaskSequenceError(done);
});

gulp.task('build',
	gulp.series(
		'build-views',
		gulp.parallel(
			'build-js',
			'build-js:vendors',
			'compile:sass',
			'copy:vendorStyles',
			'copy:styles',
			'copy:assets',
			'copy:configs',
			'i18n:pot',
			'i18n:po',
			'i18n:angular'
		),
		'build-index'
	),
	(done) => handleTaskSequenceError(done)
);

gulp.task('compile',
	gulp.series(
		'clean',
		'build',
		gulp.parallel(
			'lint',
			'unit-tests'
		)
	),
	(done) => handleTaskSequenceError(done)
);

gulp.task('dev',
	gulp.series(
		'compile',
		'mock-api',
		'browser-sync',
		gulp.parallel(
			'js:watch',
			'js-vendors:watch',
			'sass:watch',
			'views:watch',
			'configs:watch',
			'i18n:watch',
			'index:watch'
		)
	),
	(done) => {
		notificationTask('dev:notify', '\uD83C\uDF89 Success!', 'App is up and running!');
		return handleTaskSequenceError(done);
	});



/**
 * Helper tasks
 */
gulp.task('publish:zip', () => {
	const {
		name,
	} = require('./package.json');

	return gulp.src([
		`${paths.global.release}/**`,
		`!${paths.global.release}/**/*.map`,
	])
		.pipe(tar(name))
		.pipe(gzip({extension: 'zip'}))
		.pipe(addVersionToFilename())
		.pipe(gulp.dest(paths.global.dist));

});

/**
 * Copies build files into release folder.
 *
 * @task copy:build
 */
gulp.task('copy:build', () => {
	return gulp.src([`${paths.global.build}/**/*`])
		.pipe(gulp.dest(`${paths.global.release}`));
});

gulp.task('release',
	gulp.series(
		'compile',
		'copy:build',
		'publish:zip'
	),
	(done) => handleTaskSequenceError(done)
);

gulp.task('default', gulp.series('dev'));
