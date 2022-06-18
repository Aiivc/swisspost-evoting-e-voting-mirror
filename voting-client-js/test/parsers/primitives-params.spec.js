/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* global OV */

const primitivesParamsParser = require("../../src/parsers/primitives-params");
const authResponse = require('../tools/data/authResponse.json');

describe('Primitives params parser', function () {
	'use strict';

	it('should parse all the primitives', function () {
		expect(() => primitivesParamsParser.parsePrimitivesParams(authResponse)).not.toThrow();
	});
});
