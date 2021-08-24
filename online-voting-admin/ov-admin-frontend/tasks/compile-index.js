/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
/**
 * Index Tasks
 * @module tasks/compile-index
 */

const gulp = require('gulp');
const inject = require('gulp-inject');

const paths = require('../paths.json');

const {
	notificationTask,
} = require('./helpers');

/**
 * Copies index.html file to dist folder
 *
 * @task index:copy
 */
gulp.task('index:copy', () => {

	return gulp.src(paths.index.src)
		.pipe(gulp.dest(paths.index.dist));

});

/**
 * Injects all the assets into the placeholders specified in index.html
 *
 *  @task build-index
 */
gulp.task('build-index', gulp.series('index:copy', () => {

	const appFiles = gulp.src(
		[
			`${paths.global.build}/scripts/*.js`,
			`${paths.global.build}/**/*.css`,
			`!${paths.global.build}/scripts/*vendors*.js`,
			`!${paths.global.build}/${paths.global.bower_components}/**/*.css`,
		],
		{read: false}
	);

	const vendorJsFiles = gulp.src(
		[
			`${paths.global.build}/scripts/*vendors*.js`
		],
		{read: false}
	);

	const vendorCssFiles = gulp.src(
		[
			`${paths.global.build}/${paths.global.bower_components}/**/*.css`,
		],
		{read: false}
	);

	return gulp.src(paths.index.src)
		.pipe(inject(vendorCssFiles, {relative: false, name: 'vendors', ignorePath: 'build', addRootSlash: false}))
		.pipe(inject(vendorJsFiles, {relative: false, name: 'vendors', ignorePath: 'build', addRootSlash: false}))
		.pipe(inject(appFiles, {relative: false, name: 'app', ignorePath: 'build', addRootSlash: false}))
		.pipe(gulp.dest(paths.index.dist));

}));

/**
 * Watches for changes in index.html file and runs the build-index task if any change occurs.
 * If browser-sync task is also running, reloads the app in browser to display the last changes.
 *
 * @task index:watch
 */
gulp.task('index:watch', () =>
	gulp.watch([paths.index.src], gulp.series(
		'build-index',
		'browser-sync:reload'
		), () =>
			notificationTask(
				'build-index:notify',
				'\uD83C\uDF89 Building done!',
				'Index has been successfully built.'
			)
	)
);
