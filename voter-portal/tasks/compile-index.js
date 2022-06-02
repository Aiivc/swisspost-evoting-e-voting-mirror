/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

/**
 * Index Tasks
 * @module tasks/compile-index
 */

const gulp = require('gulp');
const inject = require('gulp-inject');
const {createHash} = require('crypto');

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
		.pipe(gulp.dest(paths.global.dist));

});

/**
 * Injects all the assets into the placeholders specified in index.html
 *
 *  @task inject-files-index
 */
gulp.task('inject-files-index', () => {

	const appFiles = gulp.src(
		[
			`${paths.global.dist}/*.js`,
			`${paths.global.dist}/**/*.css`,
			`!${paths.global.dist}/**/*custom*.css`,
			`!${paths.global.dist}/*vendors*.js`,
			`!${paths.global.dist}/autoMate.js`,
		]
	);

	const vendorFiles = gulp.src(
		[
			`${paths.global.dist}/*vendors*.js`,
			`${paths.global.dist}/crypto/*`,
		]
	);

	// css/custom.css has to be loaded after app's css.
	// Make sure the custom injection placeholder (<!-- custom:css -->)
	// in index.html is after the app's one (<!-- app:css -->)
	const custom = gulp.src(
		[
			`${paths.global.dist}/**/*custom*.css`,
		],
		{read: false}
	);

	const addSubresourceIntegrity = function (filepath, file, index, length, targetFile) {
		const isCssFile = filepath.endsWith('.css');
		const isJsFile = filepath.endsWith('.js');

		if (!isCssFile && !isJsFile) {
			return inject.transform.apply(inject.transform, arguments);
		}

		const hashAlgorithm = 'sha256';
		const encodedFileContents = file.contents.toString('utf8');
		const fileContentsHash = createHash(hashAlgorithm).update(encodedFileContents).digest('base64');
		const sri = `${hashAlgorithm}-${fileContentsHash}`;

		if (isCssFile) {
			return `<link rel="stylesheet" href="${filepath}" integrity="${sri}">`;
		}

		if (isJsFile) {
			return `<script src="${filepath}" integrity="${sri}"></script>`;
		}
	}


	return gulp.src(paths.index.dist)
		.pipe(inject(vendorFiles, {relative: true, name: 'vendors', transform: addSubresourceIntegrity}))
		.pipe(inject(appFiles, {relative: true, name: 'app', transform: addSubresourceIntegrity}))
		.pipe(inject(custom, {relative: true, name: 'custom'}))
		.pipe(gulp.dest(paths.global.dist));

});

/**
 * Call the compy of index and inject
 *
 *  @task build-index
 */
gulp.task('build-index', gulp.series('index:copy', 'inject-files-index'));

/**
 * Watches for changes in index.html file and runs the build-index task if any change occurs.
 * If browser-sync task is also running, reloads the app in browser to display the last changes.
 *
 * @task index:watch
 */
gulp.task('index:watch', () => {

	gulp.watch(paths.index.src, () => {

		gulp.series(
			'build-index',
			'browser-sync:reload',
			notificationTask(
				'build-index:notify',
				'\uD83C\uDF89 Building done!',
				'Index has been successfully built.'
			)
		);

	});

});
