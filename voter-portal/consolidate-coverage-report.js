/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
/**
 * This script merges all the coverage reports in one lcov.info report.
 *
 * It is called right after the test execution and coverage.
 */

const glob = require('glob');
const fs = require('fs');
const path = require('path');

const getLcovFiles = function (src) {
	return new Promise((resolve, reject) => {
		glob(`${src}/**/lcov.info`, (error, result) => {
			if (error) return reject(error);
			resolve(result);
		});
	});
};

(async function () {
	const files = await getLcovFiles('coverage');
	const mergedReport = files.reduce(
		(mergedReport, currFile) => (mergedReport += fs.readFileSync(currFile)),
		''
	);
	await fs.writeFile(
		path.resolve('./coverage/lcov.info'),
		mergedReport,
		(err) => {
			if (err) throw err;
			console.log('The lcov report has been consolidated!');
		}
	);
})();
