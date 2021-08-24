/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
/**
 * Sass Tasks
 * @module tasks/compile-sass
 */

const gulp = require('gulp');
const sass = require('gulp-sass');
const sourcemaps = require('gulp-sourcemaps');
const filesize = require('gulp-size');
const gulpif = require('gulp-if');

const {
	getCommandArguments,
	addVersionToFilename,
	notificationTask,
	notificationOnError,
} = require('./helpers');

const argv = getCommandArguments();

const paths = require('../paths.json');

/**
 * Preprocess .scss files and copies
 * the resulted .css files in dist/css folder.
 *
 * @task compile:sass
 */
gulp.task('compile:sass', () => {

	return gulp.src(`${paths.sass.src}/${paths.sass.entryFile}`)
		.pipe(addVersionToFilename())
		.pipe(gulpif(!argv.production || argv.debug, sourcemaps.init()))
		.pipe(sass().on('error', notificationOnError('\uD83D\uDE25 Sass compiling errors found!', '<%= error.message %>')))
		.pipe(gulpif(!argv.production || argv.debug, sourcemaps.write('./', {includeContent: true})))
		.pipe(filesize({showFiles: true}))
		.pipe(gulp.dest(`${paths.sass.dist}`));

});

/**
 * Preprocess .scss files and copies
 * the resulted .css files in dist/css folder.
 *
 * @task compile:sass
 */
gulp.task('copy:styles', () => {

	return gulp.src(`${paths.css.src}/**/*`)
		.pipe(gulp.dest(`${paths.css.dist}`));

});

gulp.task('copy:vendorStyles', () => {

	return gulp.src(paths.cssVendors.files, {base: `${paths.global.bower_components}`})
		.pipe(gulp.dest(`${paths.cssVendors.dist}`));

});

/**
 * Watches for changes in any .scss file and runs the compile:sass task if any change occurs.
 * If browser-sync task is also running, reloads the app in browser to display the last changes.
 *
 * @task sass:watch
 */
gulp.task('sass:watch', () => {

	gulp.watch(`${paths.sass.src}/**/*.scss`, () => {

		gulp.series(
			'compile:sass',
			'browser-sync:reload',
			notificationTask(
				'compile-sass:notify',
				'\uD83C\uDF89 Building done!',
				'Styles have been successfully built.'
			)
		);

	});

});
